package com.library.service;

import com.library.dto.LoanDtos.LoanDto;
import com.library.dto.ReportDtos.DashboardSummaryDto;
import com.library.entity.*;
import com.library.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final FineRepository fineRepository;
    private final LoanService loanService;

    public ReportService(BookRepository bookRepository,
                         BookCopyRepository bookCopyRepository,
                         UserRepository userRepository,
                         LoanRepository loanRepository,
                         ReservationRepository reservationRepository,
                         FineRepository fineRepository,
                         LoanService loanService) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.fineRepository = fineRepository;
        this.loanService = loanService;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryDto getDashboardSummary() {
        long totalBooks = bookRepository.count();
        long totalCopies = bookCopyRepository.count();
        long availableCopies = bookCopyRepository.countByStatus(CopyStatus.AVAILABLE);
        long totalMembers = userRepository.countByRole(Role.STUDENT) + userRepository.countByRole(Role.FACULTY) + userRepository.countByRole(Role.MEMBER);
        long activeLoans = loanRepository.countByStatusIn(List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE));
        long overdueLoans = loanRepository.countOverdueAsOf(LocalDate.now());
        long pendingReservations = reservationRepository.countByStatusIn(
                List.of(ReservationStatus.PENDING, ReservationStatus.READY));
        BigDecimal unpaidFines = fineRepository.sumAmountByStatus(FineStatus.UNPAID);
        BigDecimal collectedFines = fineRepository.sumAmountByStatus(FineStatus.PAID);

        return new DashboardSummaryDto(
                totalBooks,
                totalCopies,
                availableCopies,
                totalMembers,
                activeLoans,
                overdueLoans,
                pendingReservations,
                unpaidFines != null ? unpaidFines : BigDecimal.ZERO,
                collectedFines != null ? collectedFines : BigDecimal.ZERO
        );
    }

    @Transactional(readOnly = true)
    public Page<LoanDto> getOverdueReport(Pageable pageable) {
        return loanRepository.findOverdueLoans(LocalDate.now(), pageable).map(loanService::toDto);
    }
}
