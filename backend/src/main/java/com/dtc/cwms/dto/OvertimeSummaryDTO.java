package com.dtc.cwms.dto;

import com.dtc.cwms.entity.OvertimeEntry.SettlementStatus;

import java.math.BigDecimal;
import java.util.List;

public class OvertimeSummaryDTO {

    private Long workerId;
    private String workerName;
    private int year;
    private int month;
    private BigDecimal totalOvertimeHours;
    private BigDecimal totalAmount;
    private SettlementStatus overallStatus;
    private List<OvertimeEntryDTO> entries;

    public OvertimeSummaryDTO() {}

    public OvertimeSummaryDTO(Long workerId, String workerName, int year, int month,
                              BigDecimal totalOvertimeHours, BigDecimal totalAmount,
                              SettlementStatus overallStatus, List<OvertimeEntryDTO> entries) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.year = year;
        this.month = month;
        this.totalOvertimeHours = totalOvertimeHours;
        this.totalAmount = totalAmount;
        this.overallStatus = overallStatus;
        this.entries = entries;
    }

    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }
    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public BigDecimal getTotalOvertimeHours() { return totalOvertimeHours; }
    public void setTotalOvertimeHours(BigDecimal totalOvertimeHours) { this.totalOvertimeHours = totalOvertimeHours; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public SettlementStatus getOverallStatus() { return overallStatus; }
    public void setOverallStatus(SettlementStatus overallStatus) { this.overallStatus = overallStatus; }
    public List<OvertimeEntryDTO> getEntries() { return entries; }
    public void setEntries(List<OvertimeEntryDTO> entries) { this.entries = entries; }
}
