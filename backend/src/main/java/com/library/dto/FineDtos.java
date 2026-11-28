package com.library.dto;

import com.library.entity.FineStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class FineDtos {
    private FineDtos() {}

    public record CreateFineRequest(
            @NotNull(message = "Member ID is required") Long memberId,
            Long loanId,
            @NotNull(message = "Amount is required") @DecimalMin(value = "0.01", message = "Amount must be positive") BigDecimal amount,
            @NotBlank(message = "Reason is required") @Size(max = 255) String reason
    ) {}

    public record FineDto(
            Long id,
            Long loanId,
            String bookTitle,
            Long memberId,
            String memberName,
            String memberEmail,
            BigDecimal amount,
            String reason,
            FineStatus status,
            LocalDate issuedDate,
            LocalDate paidDate
    ) {}
}
