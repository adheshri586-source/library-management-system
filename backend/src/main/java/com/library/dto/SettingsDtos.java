package com.library.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public final class SettingsDtos {
    private SettingsDtos() {}

    public record LibrarySettingsDto(
            @Min(1) @Max(90) int loanDurationDays,
            @Min(1) @Max(30) int maxLoansPerMember,
            @Min(0) @Max(10) int maxRenewals,
            @NotNull @DecimalMin("0.00") BigDecimal dailyFineRate,
            @Min(1) @Max(30) int reservationHoldDays
    ) {}
}
