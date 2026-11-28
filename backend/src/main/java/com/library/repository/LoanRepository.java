package com.library.repository;

import com.library.entity.Loan;
import com.library.entity.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByMemberIdAndStatusIn(Long memberId, List<LoanStatus> statuses);
    long countByStatus(LoanStatus status);
    long countByStatusIn(List<LoanStatus> statuses);
    java.util.Optional<Loan> findFirstByBookCopyBarcodeAndStatusIn(String barcode, List<LoanStatus> statuses);

    @Query("""
        SELECT COUNT(l) FROM Loan l
        WHERE l.status IN (com.library.entity.LoanStatus.ACTIVE, com.library.entity.LoanStatus.OVERDUE)
          AND l.dueDate < :today
        """)
    long countOverdueAsOf(@Param("today") LocalDate today);

    @Query("""
        SELECT l FROM Loan l
        WHERE (:memberId IS NULL OR l.member.id = :memberId)
          AND (:status IS NULL OR l.status = :status)
          AND (:search IS NULL OR LOWER(l.bookCopy.book.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(l.bookCopy.barcode) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(l.member.fullName) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Loan> searchLoans(@Param("memberId") Long memberId,
                           @Param("status") LoanStatus status,
                           @Param("search") String search,
                           Pageable pageable);

    @Query("""
        SELECT l FROM Loan l
        WHERE l.status IN (com.library.entity.LoanStatus.ACTIVE, com.library.entity.LoanStatus.OVERDUE)
          AND l.dueDate < :today
        """)
    Page<Loan> findOverdueLoans(@Param("today") LocalDate today, Pageable pageable);
}
