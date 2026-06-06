package com.dtc.cwms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AttendanceDTO {

    private Long id;
    private Long workerId;
    private String workerName;
    private String workerDesignation;
    private Long siteId;
    private String siteName;
    private String siteLocation;
    private LocalDateTime clockIn;
    private LocalDateTime clockOut;
    private BigDecimal totalHours;
    private BigDecimal overtimeHours;
    private Boolean flagged;

    public AttendanceDTO() {}

    public AttendanceDTO(Long id, Long workerId, String workerName, String workerDesignation,
                         Long siteId, String siteName, String siteLocation,
                         LocalDateTime clockIn, LocalDateTime clockOut,
                         BigDecimal totalHours, BigDecimal overtimeHours, Boolean flagged) {
        this.id = id;
        this.workerId = workerId;
        this.workerName = workerName;
        this.workerDesignation = workerDesignation;
        this.siteId = siteId;
        this.siteName = siteName;
        this.siteLocation = siteLocation;
        this.clockIn = clockIn;
        this.clockOut = clockOut;
        this.totalHours = totalHours;
        this.overtimeHours = overtimeHours;
        this.flagged = flagged;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }
    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }
    public String getWorkerDesignation() { return workerDesignation; }
    public void setWorkerDesignation(String workerDesignation) { this.workerDesignation = workerDesignation; }
    public Long getSiteId() { return siteId; }
    public void setSiteId(Long siteId) { this.siteId = siteId; }
    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }
    public String getSiteLocation() { return siteLocation; }
    public void setSiteLocation(String siteLocation) { this.siteLocation = siteLocation; }
    public LocalDateTime getClockIn() { return clockIn; }
    public void setClockIn(LocalDateTime clockIn) { this.clockIn = clockIn; }
    public LocalDateTime getClockOut() { return clockOut; }
    public void setClockOut(LocalDateTime clockOut) { this.clockOut = clockOut; }
    public BigDecimal getTotalHours() { return totalHours; }
    public void setTotalHours(BigDecimal totalHours) { this.totalHours = totalHours; }
    public BigDecimal getOvertimeHours() { return overtimeHours; }
    public void setOvertimeHours(BigDecimal overtimeHours) { this.overtimeHours = overtimeHours; }
    public Boolean getFlagged() { return flagged; }
    public void setFlagged(Boolean flagged) { this.flagged = flagged; }
}
