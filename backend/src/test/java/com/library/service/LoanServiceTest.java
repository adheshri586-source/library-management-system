package com.library.service;

import com.library.dto.LoanDtos.IssueLoanRequest;
import com.library.dto.LoanDtos.LoanDto;
import com.library.dto.LoanDtos.ReturnLoanRequest;
import com.library.dto.ReservationDtos.CreateReservationRequest;
import com.library.entity.*;
import com.library.exception.BusinessRuleException;
import com.library.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LoanServiceTest {

    @Autowired private LoanService loanService;
    @Autowired private ReservationService reservationService;
    @Autowired private FineRepository fineRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private BookCopyRepository bookCopyRepository;
    @Autowired private LibrarySettingsRepository settingsRepository;

    private User librarian;
    private User member1;
    private User member2;
    private Book book;
    private BookCopy copy1;

    @BeforeEach
    void setUp() {
        LibrarySettings settings = new LibrarySettings();
        settings.setId(1L);
        settings.setLoanDurationDays(14);
        settings.setMaxLoansPerMember(2);
        settings.setMaxRenewals(1);
        settings.setDailyFineRate(new BigDecimal("2.00"));
        settings.setReservationHoldDays(3);
        settingsRepository.save(settings);

        librarian = createUser("Librarian", "lib@test.com", Role.LIBRARIAN);
        member1 = createUser("Member One", "m1@test.com", Role.MEMBER);
        member2 = createUser("Member Two", "m2@test.com", Role.MEMBER);

        Category cat = new Category();
        cat.setName("CS-" + System.nanoTime());
        cat = categoryRepository.save(cat);

        book = new Book();
        book.setIsbn("978-" + System.nanoTime());
        book.setTitle("Clean Architecture");
        book.setAuthor("Robert C. Martin");
        book.setCategory(cat);
        book = bookRepository.save(book);

        copy1 = new BookCopy();
        copy1.setBook(book);
        copy1.setBarcode("BC-TEST-" + System.nanoTime());
        copy1.setStatus(CopyStatus.AVAILABLE);
        copy1 = bookCopyRepository.save(copy1);
    }

    private User createUser(String name, String email, Role role) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash("hashed");
        u.setRole(role);
        u.setActive(true);
        return userRepository.save(u);
    }

    @Test
    void issueAndReturnOnTime_updatesCopyStatusAndNoFine() {
        LocalDate issueDate = LocalDate.now();
        LoanDto loan = loanService.issueLoanOnDate(
                new IssueLoanRequest(member1.getId(), copy1.getId(), null, "Test issue"),
                librarian, issueDate);

        assertEquals(LoanStatus.ACTIVE, loan.status());
        assertEquals(issueDate.plusDays(14), loan.dueDate());
        assertEquals(CopyStatus.ISSUED, bookCopyRepository.findById(copy1.getId()).orElseThrow().getStatus());

        LoanDto returned = loanService.returnLoanOnDate(loan.id(), new ReturnLoanRequest("Good"), issueDate.plusDays(10));
        assertEquals(LoanStatus.RETURNED, returned.status());
        assertEquals(CopyStatus.AVAILABLE, bookCopyRepository.findById(copy1.getId()).orElseThrow().getStatus());
        assertEquals(BigDecimal.ZERO, fineRepository.sumAmountByMemberAndStatus(member1.getId(), FineStatus.UNPAID));
    }

    @Test
    void returnOverdue_createsCalculatedFine() {
        LocalDate issueDate = LocalDate.now().minusDays(20);
        LoanDto loan = loanService.issueLoanOnDate(
                new IssueLoanRequest(member1.getId(), copy1.getId(), null, null),
                librarian, issueDate);

        // Due issueDate + 14 days = 6 days ago. Returned 2 days ago -> 4 days late * $2.00 = $8.00
        loanService.returnLoanOnDate(loan.id(), null, issueDate.plusDays(18));

        BigDecimal unpaid = fineRepository.sumAmountByMemberAndStatus(member1.getId(), FineStatus.UNPAID);
        assertEquals(0, new BigDecimal("8.00").compareTo(unpaid));
    }

    @Test
    void renewLoan_extendsDueDateAndEnforcesMaxRenewals() {
        LocalDate issueDate = LocalDate.now();
        LoanDto loan = loanService.issueLoanOnDate(
                new IssueLoanRequest(member1.getId(), copy1.getId(), null, null),
                librarian, issueDate);

        LoanDto renewed = loanService.renewLoanOnDate(loan.id(), member1, issueDate.plusDays(5));
        assertEquals(1, renewed.renewalCount());
        assertEquals(issueDate.plusDays(28), renewed.dueDate());

        // Max renewals is 1, so second renewal must fail
        assertThrows(BusinessRuleException.class,
                () -> loanService.renewLoanOnDate(loan.id(), member1, issueDate.plusDays(6)));
    }

    @Test
    void returnBookWithPendingReservation_promotesReservationToReady() {
        LocalDate issueDate = LocalDate.now();
        LoanDto loan = loanService.issueLoanOnDate(
                new IssueLoanRequest(member1.getId(), copy1.getId(), null, null),
                librarian, issueDate);

        var res = reservationService.create(new CreateReservationRequest(book.getId(), member2.getId()), member2);
        assertEquals(ReservationStatus.PENDING, res.status());
        assertEquals(1, res.queuePosition());

        // Renewal should be blocked while reservation is pending
        assertThrows(BusinessRuleException.class,
                () -> loanService.renewLoanOnDate(loan.id(), member1, issueDate.plusDays(3)));

        // Returning the book should reserve the copy for member2
        loanService.returnLoanOnDate(loan.id(), null, issueDate.plusDays(5));
        assertEquals(CopyStatus.RESERVED, bookCopyRepository.findById(copy1.getId()).orElseThrow().getStatus());
    }
}
