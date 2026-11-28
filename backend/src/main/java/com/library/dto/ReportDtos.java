package com.library.dto;

import java.math.BigDecimal;

public final class ReportDtos {
    private ReportDtos() {}

    public record DashboardSummaryDto(
            long totalBooks,
            long totalCopies,
            long availableCopies,
            long totalMembers,
            long activeLoans,
            long overdueLoans,
            long pendingReservations,
            BigDecimal unpaidFinesTotal,
            BigDecimal collectedFinesTotal
    ) {}
}
