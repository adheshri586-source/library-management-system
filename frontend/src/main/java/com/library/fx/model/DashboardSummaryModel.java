package com.library.fx.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DashboardSummaryModel {
    private long totalBooks;
    private long totalCopies;
    private long availableCopies;
    private long totalMembers;
    private long activeLoans;
    private long overdueLoans;
    private long pendingReservations;
    private BigDecimal unpaidFinesTotal;
    private BigDecimal collectedFinesTotal;

    public long getTotalBooks() { return totalBooks; }
    public void setTotalBooks(long totalBooks) { this.totalBooks = totalBooks; }
    public long getTotalCopies() { return totalCopies; }
    public void setTotalCopies(long totalCopies) { this.totalCopies = totalCopies; }
    public long getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(long availableCopies) { this.availableCopies = availableCopies; }
    public long getTotalMembers() { return totalMembers; }
    public void setTotalMembers(long totalMembers) { this.totalMembers = totalMembers; }
    public long getActiveLoans() { return activeLoans; }
    public void setActiveLoans(long activeLoans) { this.activeLoans = activeLoans; }
    public long getOverdueLoans() { return overdueLoans; }
    public void setOverdueLoans(long overdueLoans) { this.overdueLoans = overdueLoans; }
    public long getPendingReservations() { return pendingReservations; }
    public void setPendingReservations(long pendingReservations) { this.pendingReservations = pendingReservations; }
    public BigDecimal getUnpaidFinesTotal() { return unpaidFinesTotal; }
    public void setUnpaidFinesTotal(BigDecimal unpaidFinesTotal) { this.unpaidFinesTotal = unpaidFinesTotal; }
    public BigDecimal getCollectedFinesTotal() { return collectedFinesTotal; }
    public void setCollectedFinesTotal(BigDecimal collectedFinesTotal) { this.collectedFinesTotal = collectedFinesTotal; }
}
