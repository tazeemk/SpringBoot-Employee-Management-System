package com.dtc.cwms.dto;

import com.dtc.cwms.entity.OvertimeEntry.SettlementStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OvertimeEntryDTO {

    private Long id;
    private Long workerId;
    private String workerName;
    private Long attendanceLogId;
    private LocalDate overtimeDate;
    private BigDecimal overtimeHours;
    private BigDecimal overtimeRate;
    private BigDecimal amount;
    private SettlementStatus settlementStatus;

    public OvertimeEntryDTO() {}

    public OvertimeEntryDTO(Long id, Long workerId, String workerName, Long attendanceLogId,
                            LocalDate overtimeDate, BigDecimal overtimeHours, BigDecimal overtimeRate,
                            BigDecimal amount, SettlementStatus settlementStatus) {
        this.id = id;
        this.workerId = workerId;
        this.workerName = workerName;
        this.attendanceLogId = attendanceLogId;
        this.overtimeDate = overtimeDate;
        this.overtimeHours = overtimeHours;
        this.overtimeRate = overtimeRate;
        this.amount = amount;
        this.settlementStatus = settlementStatus;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }
    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }
    public Long getAttendanceLogId() { return attendanceLogId; }
    public void setAttendanceLogId(Long attendanceLogId) { this.attendanceLogId = attendanceLogId; }
    public LocalDate getOvertimeDate() { return overtimeDate; }
    public void setOvertimeDate(LocalDate overtimeDate) { this.overtimeDate = overtimeDate; }
    public BigDecimal getOvertimeHours() { return overtimeHours; }
    public void setOvertimeHours(BigDecimal overtimeHours) { this.overtimeHours = overtimeHours; }
    public BigDecimal getOvertimeRate() { return overtimeRate; }
    public void setOvertimeRate(BigDecimal overtimeRate) { this.overtimeRate = overtimeRate; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public SettlementStatus getSettlementStatus() { return settlementStatus; }
    public void setSettlementStatus(SettlementStatus settlementStatus) { this.settlementStatus = settlementStatus; }
}
