package com.dtc.cwms.event;

import java.math.BigDecimal;
import java.util.List;

public class OvertimeSettledEvent {

    private Long workerId;
    private String workerName;
    private int year;
    private int month;
    private List<Long> settledEntryIds;
    private BigDecimal totalPayout;

    public OvertimeSettledEvent(Long workerId, String workerName, int year, int month,
                                List<Long> settledEntryIds, BigDecimal totalPayout) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.year = year;
        this.month = month;
        this.settledEntryIds = settledEntryIds;
        this.totalPayout = totalPayout;
    }

    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }
    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public List<Long> getSettledEntryIds() { return settledEntryIds; }
    public void setSettledEntryIds(List<Long> settledEntryIds) { this.settledEntryIds = settledEntryIds; }
    public BigDecimal getTotalPayout() { return totalPayout; }
    public void setTotalPayout(BigDecimal totalPayout) { this.totalPayout = totalPayout; }
}
