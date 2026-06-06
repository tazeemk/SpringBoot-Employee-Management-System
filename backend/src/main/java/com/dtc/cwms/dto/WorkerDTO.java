package com.dtc.cwms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class WorkerDTO {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian phone number (10 digits starting with 6-9)")
    private String phone;

    @NotBlank(message = "Designation is required")
    private String designation;

    @NotNull(message = "Daily wage rate is required")
    @DecimalMin(value = "0.01")
    private BigDecimal dailyWageRate;

    private Boolean active;

    public WorkerDTO() {}

    public WorkerDTO(Long id, String name, String phone, String designation,
                     BigDecimal dailyWageRate, Boolean active) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.designation = designation;
        this.dailyWageRate = dailyWageRate;
        this.active = active;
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
}
