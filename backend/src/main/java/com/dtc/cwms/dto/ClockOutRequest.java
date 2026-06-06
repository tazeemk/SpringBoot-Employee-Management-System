package com.dtc.cwms.dto;

import jakarta.validation.constraints.NotNull;

public class ClockOutRequest {

    @NotNull(message = "Worker ID is required")
    private Long workerId;

    public ClockOutRequest() {}

    public ClockOutRequest(Long workerId) {
        this.workerId = workerId;
    }

    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }
}
