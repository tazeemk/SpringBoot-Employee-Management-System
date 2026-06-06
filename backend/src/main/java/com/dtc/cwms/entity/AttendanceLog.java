package com.dtc.cwms.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance_logs", indexes = {
        @Index(name = "idx_attendance_worker", columnList = "worker_id"),
        @Index(name = "idx_attendance_site", columnList = "site_id"),
        @Index(name = "idx_attendance_clock_in", columnList = "clock_in"),
        @Index(name = "idx_attendance_flagged", columnList = "flagged"),
        @Index(name = "idx_attendance_worker_active", columnList = "worker_id, clock_out")
})
public class AttendanceLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id", nullable = false)
    private Site site;

    @Column(name = "clock_in", nullable = false)
    private LocalDateTime clockIn;

    @Column(name = "clock_out")
    private LocalDateTime clockOut;

    @Column(name = "total_hours", precision = 5, scale = 2)
    private BigDecimal totalHours;

    @Column(name = "overtime_hours", precision = 5, scale = 2)
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean flagged = false;

    @OneToOne(mappedBy = "attendanceLog", fetch = FetchType.LAZY)
    private OvertimeEntry overtimeEntry;

    public AttendanceLog() {}

    public AttendanceLog(Long id, Worker worker, Site site, LocalDateTime clockIn, LocalDateTime clockOut,
                         BigDecimal totalHours, BigDecimal overtimeHours, Boolean flagged, OvertimeEntry overtimeEntry) {
        this.id = id;
        this.worker = worker;
        this.site = site;
        this.clockIn = clockIn;
        this.clockOut = clockOut;
        this.totalHours = totalHours;
        this.overtimeHours = overtimeHours;
        this.flagged = flagged;
        this.overtimeEntry = overtimeEntry;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Worker getWorker() { return worker; }
    public void setWorker(Worker worker) { this.worker = worker; }
    public Site getSite() { return site; }
    public void setSite(Site site) { this.site = site; }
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
    public OvertimeEntry getOvertimeEntry() { return overtimeEntry; }
    public void setOvertimeEntry(OvertimeEntry overtimeEntry) { this.overtimeEntry = overtimeEntry; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AttendanceLog)) return false;
        AttendanceLog that = (AttendanceLog) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() { return getClass().hashCode(); }
}
