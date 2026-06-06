package com.dtc.cwms.dto;

import java.math.BigDecimal;

public class DashboardDTO {

    private long totalWorkers;
    private long activeWorkers;
    private long todayAttendance;
    private long activeWorkersOnSite;
    private BigDecimal monthlyOvertimePayout;
    private long pendingSettlements;

    public DashboardDTO() {}

    public DashboardDTO(long totalWorkers, long activeWorkers, long todayAttendance,
                        long activeWorkersOnSite, BigDecimal monthlyOvertimePayout, long pendingSettlements) {
        this.totalWorkers = totalWorkers;
        this.activeWorkers = activeWorkers;
        this.todayAttendance = todayAttendance;
        this.activeWorkersOnSite = activeWorkersOnSite;
        this.monthlyOvertimePayout = monthlyOvertimePayout;
        this.pendingSettlements = pendingSettlements;
    }

    public long getTotalWorkers() { return totalWorkers; }
    public void setTotalWorkers(long totalWorkers) { this.totalWorkers = totalWorkers; }
    public long getActiveWorkers() { return activeWorkers; }
    public void setActiveWorkers(long activeWorkers) { this.activeWorkers = activeWorkers; }
    public long getTodayAttendance() { return todayAttendance; }
    public void setTodayAttendance(long todayAttendance) { this.todayAttendance = todayAttendance; }
    public long getActiveWorkersOnSite() { return activeWorkersOnSite; }
    public void setActiveWorkersOnSite(long activeWorkersOnSite) { this.activeWorkersOnSite = activeWorkersOnSite; }
    public BigDecimal getMonthlyOvertimePayout() { return monthlyOvertimePayout; }
    public void setMonthlyOvertimePayout(BigDecimal monthlyOvertimePayout) { this.monthlyOvertimePayout = monthlyOvertimePayout; }
    public long getPendingSettlements() { return pendingSettlements; }
    public void setPendingSettlements(long pendingSettlements) { this.pendingSettlements = pendingSettlements; }
}
