package com.library.service;

import com.library.dto.LoanDtos.*;
import com.library.entity.*;
import com.library.exception.BusinessRuleException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookCopyRepository bookCopyRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final FineRepository fineRepository;
    private final SettingsService settingsService;

    public LoanService(LoanRepository loanRepository,
                       BookCopyRepository bookCopyRepository,
                       UserRepository userRepository,
                       ReservationRepository reservationRepository,
                       FineRepository fineRepository,
                       SettingsService settingsService) {
        this.loanRepository = loanRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.fineRepository = fineRepository;
        this.settingsService = settingsService;
    }

    @Transactional(readOnly = true)
    public Page<LoanDto> searchLoans(Long memberId, LoanStatus status, String search, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        return loanRepository.searchLoans(memberId, status, normalized, pageable).map(this::toDto);
    }

    @Transactional
    public LoanDto issueLoan(IssueLoanRequest request, User issuedBy) {
        return issueLoanOnDate(request, issuedBy, LocalDate.now());
    }

    @Transactional
    public LoanDto issueLoanOnDate(IssueLoanRequest request, User issuedBy, LocalDate issueDate) {
        User member = userRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + request.memberId()));
        if (!member.isActive()) {
            throw new BusinessRuleException("Member account is inactive.");
        }

        LibrarySettings settings = settingsService.getOrCreateSettings();
        long activeLoans = loanRepository.countByMemberIdAndStatusIn(
                member.getId(), List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE));
        if (activeLoans >= settings.getMaxLoansPerMember()) {
            throw new BusinessRuleException("Member has reached the maximum loan limit of " + settings.getMaxLoansPerMember() + ".");
        }

        BookCopy copy;
        if (request.bookCopyId() != null) {
            copy = bookCopyRepository.findById(request.bookCopyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book copy not found: " + request.bookCopyId()));
        } else if (request.bookId() != null) {
            copy = bookCopyRepository.findFirstByBookIdAndStatus(request.bookId(), CopyStatus.AVAILABLE)
                    .orElseThrow(() -> new BusinessRuleException("No available copies for the selected book."));
        } else {
            throw new BusinessRuleException("Either bookCopyId or bookId must be provided.");
        }

        if (copy.getStatus() == CopyStatus.RESERVED) {
            Reservation readyRes = reservationRepository
                    .findFirstByBookIdAndStatusOrderByQueuePositionAsc(copy.getBook().getId(), ReservationStatus.READY)
                    .orElse(null);
            if (readyRes != null && readyRes.getMember().getId().equals(member.getId())) {
                readyRes.setStatus(ReservationStatus.FULFILLED);
                reservationRepository.save(readyRes);
            } else {
                throw new BusinessRuleException("This copy is reserved for another member.");
            }
        } else if (copy.getStatus() != CopyStatus.AVAILABLE) {
            throw new BusinessRuleException("Book copy is not available (status: " + copy.getStatus() + ").");
        }

        copy.setStatus(CopyStatus.ISSUED);
        bookCopyRepository.save(copy);

        Loan loan = new Loan();
        loan.setBookCopy(copy);
        loan.setMember(member);
        loan.setIssuedBy(issuedBy);
        loan.setIssueDate(issueDate);
        loan.setDueDate(issueDate.plusDays(settings.getLoanDurationDays()));
        loan.setRenewalCount(0);
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setNotes(request.notes());

        return toDto(loanRepository.save(loan));
    }

    @Transactional
    public LoanDto returnLoan(Long loanId, ReturnLoanRequest request) {
        return returnLoanOnDate(loanId, request, LocalDate.now());
    }

    @Transactional
    public LoanDto returnLoanByBarcode(String barcode, ReturnLoanRequest request, User caller) {
        if (barcode == null || barcode.isBlank()) {
            throw new BusinessRuleException("Barcode is required for return.");
        }
        Loan loan = loanRepository.findFirstByBookCopyBarcodeAndStatusIn(
                barcode.trim(), List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE))
                .orElseThrow(() -> new ResourceNotFoundException("No active loan found for barcode: " + barcode));

        if (caller != null && caller.getRole() == Role.MEMBER && !loan.getMember().getId().equals(caller.getId())) {
            throw new BusinessRuleException("Members can only return their own borrowed books.");
        }
        return returnLoanOnDate(loan.getId(), request, LocalDate.now());
    }

    @Transactional
    public LoanDto returnLoanOnDate(Long loanId, ReturnLoanRequest request, LocalDate returnDate) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new BusinessRuleException("This loan has already been returned.");
        }

        LibrarySettings settings = settingsService.getOrCreateSettings();
        loan.setReturnDate(returnDate);
        loan.setStatus(LoanStatus.RETURNED);
        if (request != null && request.notes() != null && !request.notes().isBlank()) {
            loan.setNotes(request.notes());
        }

        if (returnDate.isAfter(loan.getDueDate())) {
            long daysLate = ChronoUnit.DAYS.between(loan.getDueDate(), returnDate);
            BigDecimal fineAmount = settings.getDailyFineRate().multiply(BigDecimal.valueOf(daysLate));
            if (fineAmount.compareTo(BigDecimal.ZERO) > 0) {
                Fine fine = new Fine();
                fine.setLoan(loan);
                fine.setMember(loan.getMember());
                fine.setAmount(fineAmount);
                fine.setReason("Overdue return (" + daysLate + " day" + (daysLate == 1 ? "" : "s") + " late) for \"" + loan.getBookCopy().getBook().getTitle() + "\"");
                fine.setStatus(FineStatus.UNPAID);
                fine.setIssuedDate(returnDate);
                fineRepository.save(fine);
            }
        }

        BookCopy copy = loan.getBookCopy();
        Reservation nextPending = reservationRepository
                .findFirstByBookIdAndStatusOrderByQueuePositionAsc(copy.getBook().getId(), ReservationStatus.PENDING)
                .orElse(null);

        if (nextPending != null) {
            copy.setStatus(CopyStatus.RESERVED);
            nextPending.setStatus(ReservationStatus.READY);
            nextPending.setExpiresAt(returnDate.plusDays(settings.getReservationHoldDays()));
            reservationRepository.save(nextPending);
        } else {
            copy.setStatus(CopyStatus.AVAILABLE);
        }
        bookCopyRepository.save(copy);

        return toDto(loanRepository.save(loan));
    }

    @Transactional
    public LoanDto renewLoan(Long loanId, User caller) {
        return renewLoanOnDate(loanId, caller, LocalDate.now());
    }

    @Transactional
    public LoanDto renewLoanOnDate(Long loanId, User caller, LocalDate currentDate) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));

        if (caller.getRole() == Role.MEMBER && !loan.getMember().getId().equals(caller.getId())) {
            throw new BusinessRuleException("Members can only renew their own loans.");
        }
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new BusinessRuleException("Cannot renew a returned loan.");
        }
        if (currentDate.isAfter(loan.getDueDate())) {
            throw new BusinessRuleException("Overdue loans cannot be renewed. Please return the book and settle any fines.");
        }

        LibrarySettings settings = settingsService.getOrCreateSettings();
        if (loan.getRenewalCount() >= settings.getMaxRenewals()) {
            throw new BusinessRuleException("Maximum renewal limit (" + settings.getMaxRenewals() + ") reached.");
        }

        boolean hasPendingReservations = !reservationRepository
                .findByBookIdAndStatusInOrderByQueuePositionAsc(
                        loan.getBookCopy().getBook().getId(),
                        List.of(ReservationStatus.PENDING))
                .isEmpty();
        if (hasPendingReservations) {
            throw new BusinessRuleException("Cannot renew because another member has reserved this book.");
        }

        loan.setDueDate(loan.getDueDate().plusDays(settings.getLoanDurationDays()));
        loan.setRenewalCount(loan.getRenewalCount() + 1);
        return toDto(loanRepository.save(loan));
    }

    public LoanDto toDto(Loan l) {
        LocalDate today = LocalDate.now();
        boolean isOverdue = l.getStatus() != LoanStatus.RETURNED && today.isAfter(l.getDueDate());
        long overdueDays = isOverdue ? ChronoUnit.DAYS.between(l.getDueDate(), today) : 0;
        return new LoanDto(
                l.getId(),
                l.getBookCopy().getId(),
                l.getBookCopy().getBarcode(),
                l.getBookCopy().getBook().getId(),
                l.getBookCopy().getBook().getTitle(),
                l.getBookCopy().getBook().getIsbn(),
                l.getMember().getId(),
                l.getMember().getFullName(),
                l.getMember().getEmail(),
                l.getMember().getMembershipCode(),
                l.getIssuedBy() != null ? l.getIssuedBy().getFullName() : "System",
                l.getIssueDate(),
                l.getDueDate(),
                l.getReturnDate(),
                l.getRenewalCount(),
                isOverdue ? LoanStatus.OVERDUE : l.getStatus(),
                isOverdue,
                overdueDays,
                l.getNotes()
        );
    }
}
