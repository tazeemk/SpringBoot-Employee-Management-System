package com.dtc.cwms.dto;

import java.math.BigDecimal;

public class SettlementResultDTO {

    private Long workerId;
    private String workerName;
    private int year;
    private int month;
    private int entriesSettled;
    private BigDecimal totalPayout;
    private String message;

    public SettlementResultDTO() {}

    public SettlementResultDTO(Long workerId, String workerName, int year, int month,
                               int entriesSettled, BigDecimal totalPayout, String message) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.year = year;
        this.month = month;
        this.entriesSettled = entriesSettled;
        this.totalPayout = totalPayout;
        this.message = message;
    }

    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }
    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public int getEntriesSettled() { return entriesSettled; }
    public void setEntriesSettled(int entriesSettled) { this.entriesSettled = entriesSettled; }
    public BigDecimal getTotalPayout() { return totalPayout; }
    public void setTotalPayout(BigDecimal totalPayout) { this.totalPayout = totalPayout; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
