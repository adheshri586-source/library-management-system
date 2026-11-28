package com.library.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "library_settings")
public class LibrarySettings {

    @Id
    private Long id = 1L;

    @Column(name = "loan_duration_days", nullable = false)
    private int loanDurationDays = 14;

    @Column(name = "max_loans_per_member", nullable = false)
    private int maxLoansPerMember = 5;

    @Column(name = "max_renewals", nullable = false)
    private int maxRenewals = 2;

    @Column(name = "daily_fine_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyFineRate = new BigDecimal("1.50");

    @Column(name = "reservation_hold_days", nullable = false)
    private int reservationHoldDays = 3;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getLoanDurationDays() { return loanDurationDays; }
    public void setLoanDurationDays(int loanDurationDays) { this.loanDurationDays = loanDurationDays; }
    public int getMaxLoansPerMember() { return maxLoansPerMember; }
    public void setMaxLoansPerMember(int maxLoansPerMember) { this.maxLoansPerMember = maxLoansPerMember; }
    public int getMaxRenewals() { return maxRenewals; }
    public void setMaxRenewals(int maxRenewals) { this.maxRenewals = maxRenewals; }
    public BigDecimal getDailyFineRate() { return dailyFineRate; }
    public void setDailyFineRate(BigDecimal dailyFineRate) { this.dailyFineRate = dailyFineRate; }
    public int getReservationHoldDays() { return reservationHoldDays; }
    public void setReservationHoldDays(int reservationHoldDays) { this.reservationHoldDays = reservationHoldDays; }
}
