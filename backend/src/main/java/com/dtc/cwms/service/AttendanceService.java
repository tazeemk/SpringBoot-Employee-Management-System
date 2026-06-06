package com.dtc.cwms.service;

import com.dtc.cwms.dto.*;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface AttendanceService {
    AttendanceDTO clockIn(ClockInRequest request);
    AttendanceDTO clockOut(ClockOutRequest request);
    List<ActiveWorkerDTO> getActiveWorkers();
    PagedResponse<AttendanceDTO> getAttendanceLogs(Long workerId, Long siteId,
                                                    LocalDateTime from, LocalDateTime to,
                                                    Pageable pageable);
}
