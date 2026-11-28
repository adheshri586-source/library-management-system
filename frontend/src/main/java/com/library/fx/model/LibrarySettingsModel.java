package com.library.fx.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LibrarySettingsModel {
    private int loanDurationDays;
    private int maxLoansPerMember;
    private int maxRenewals;
    private BigDecimal dailyFineRate;
    private int reservationHoldDays;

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
