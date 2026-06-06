package com.dtc.cwms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "workers", indexes = {
        @Index(name = "idx_worker_phone", columnList = "phone"),
        @Index(name = "idx_worker_active", columnList = "active"),
        @Index(name = "idx_worker_designation", columnList = "designation")
})
public class Worker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian phone number")
    @Column(nullable = false, unique = true, length = 15)
    private String phone;

    @NotBlank(message = "Designation is required")
    @Column(nullable = false, length = 50)
    private String designation;

    @NotNull(message = "Daily wage rate is required")
    @DecimalMin(value = "0.01", message = "Daily wage rate must be positive")
    @Column(name = "daily_wage_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyWageRate;

    @Column(nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "worker", fetch = FetchType.LAZY)
    private List<AttendanceLog> attendanceLogs;

    @OneToMany(mappedBy = "worker", fetch = FetchType.LAZY)
    private List<OvertimeEntry> overtimeEntries;

    public Worker() {}

    public Worker(Long id, String name, String phone, String designation,
                  BigDecimal dailyWageRate, Boolean active,
                  List<AttendanceLog> attendanceLogs, List<OvertimeEntry> overtimeEntries) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.designation = designation;
        this.dailyWageRate = dailyWageRate;
        this.active = active;
        this.attendanceLogs = attendanceLogs;
        this.overtimeEntries = overtimeEntries;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public BigDecimal getDailyWageRate() { return dailyWageRate; }
    public void setDailyWageRate(BigDecimal dailyWageRate) { this.dailyWageRate = dailyWageRate; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public List<AttendanceLog> getAttendanceLogs() { return attendanceLogs; }
    public void setAttendanceLogs(List<AttendanceLog> attendanceLogs) { this.attendanceLogs = attendanceLogs; }
    public List<OvertimeEntry> getOvertimeEntries() { return overtimeEntries; }
    public void setOvertimeEntries(List<OvertimeEntry> overtimeEntries) { this.overtimeEntries = overtimeEntries; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Worker)) return false;
        Worker that = (Worker) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() { return getClass().hashCode(); }

    @Override
    public String toString() {
        return "Worker{id=" + id + ", name='" + name + "', designation='" + designation + "', active=" + active + "}";
    }
}
