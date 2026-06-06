package com.dtc.cwms.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ActiveWorkerDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long workerId;
    private String workerName;
    private String designation;
    private Long siteId;
    private String siteName;
    private Long attendanceLogId;
    private LocalDateTime clockIn;

    public ActiveWorkerDTO() {}

    public ActiveWorkerDTO(Long workerId, String workerName, String designation,
                           Long siteId, String siteName, Long attendanceLogId, LocalDateTime clockIn) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.designation = designation;
        this.siteId = siteId;
        this.siteName = siteName;
        this.attendanceLogId = attendanceLogId;
        this.clockIn = clockIn;
    }

    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }

    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public Long getSiteId() { return siteId; }
    public void setSiteId(Long siteId) { this.siteId = siteId; }

    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }

    public Long getAttendanceLogId() { return attendanceLogId; }
    public void setAttendanceLogId(Long attendanceLogId) { this.attendanceLogId = attendanceLogId; }

    public LocalDateTime getClockIn() { return clockIn; }
    public void setClockIn(LocalDateTime clockIn) { this.clockIn = clockIn; }

    @Override
    public String toString() {
        return "ActiveWorkerDTO{workerId=" + workerId + ", workerName='" + workerName +
               "', siteId=" + siteId + ", siteName='" + siteName + "'}";
    }
}
