package com.library.dto;

import com.library.entity.LoanStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class LoanDtos {
    private LoanDtos() {}

    public record IssueLoanRequest(
            @NotNull(message = "Member ID is required") Long memberId,
            Long bookCopyId,
            Long bookId,
            @Size(max = 255) String notes
    ) {}

    public record ReturnLoanRequest(
            @Size(max = 255) String notes
    ) {}

    public record LoanDto(
            Long id,
            Long bookCopyId,
            String barcode,
            Long bookId,
            String bookTitle,
            String bookIsbn,
            Long memberId,
            String memberName,
            String memberEmail,
            String membershipCode,
            String issuedByName,
            LocalDate issueDate,
            LocalDate dueDate,
            LocalDate returnDate,
            int renewalCount,
            LoanStatus status,
            boolean overdue,
            long overdueDays,
            String notes
    ) {}
}
