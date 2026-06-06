package com.dtc.cwms.service.impl;

import com.dtc.cwms.dto.DashboardDTO;
import com.dtc.cwms.entity.OvertimeEntry.SettlementStatus;
import com.dtc.cwms.repository.AttendanceLogRepository;
import com.dtc.cwms.repository.OvertimeEntryRepository;
import com.dtc.cwms.repository.WorkerRepository;
import com.dtc.cwms.service.AttendanceService;
import com.dtc.cwms.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private AttendanceLogRepository attendanceLogRepository;
    @Autowired
    private OvertimeEntryRepository overtimeEntryRepository;
    @Autowired
    private AttendanceService attendanceService;

    @Override
    public DashboardDTO getDashboard() {
        long totalWorkers = workerRepository.count();
        long activeWorkers = workerRepository.findByActiveTrue().size();

        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        long todayAttendance = attendanceLogRepository
                .findLogsFiltered(null, null, startOfDay, endOfDay,
                        org.springframework.data.domain.PageRequest.of(0, Integer.MAX_VALUE))
                .getTotalElements();

        long activeOnSite = attendanceService.getActiveWorkers().size();

        LocalDate now = LocalDate.now();
        BigDecimal monthlyOtPayout = overtimeEntryRepository
                .sumAmountByWorkerAndMonth(null, now.getYear(), now.getMonthValue());

        long pendingSettlements = 0;

        DashboardDTO dto = new DashboardDTO();
        dto.setTotalWorkers(totalWorkers);
        dto.setActiveWorkers(activeWorkers);
        dto.setTodayAttendance(todayAttendance);
        dto.setActiveWorkersOnSite(activeOnSite);
        dto.setMonthlyOvertimePayout(monthlyOtPayout != null ? monthlyOtPayout : BigDecimal.ZERO);
        dto.setPendingSettlements(pendingSettlements);
        return dto;
    }
}
