package com.dtc.cwms.service.impl;

import com.dtc.cwms.dto.*;
import com.dtc.cwms.entity.AttendanceLog;
import com.dtc.cwms.entity.OvertimeEntry;
import com.dtc.cwms.entity.Site;
import com.dtc.cwms.entity.Worker;
import com.dtc.cwms.exception.BusinessException;
import com.dtc.cwms.exception.ConflictException;
import com.dtc.cwms.exception.ResourceNotFoundException;
import com.dtc.cwms.repository.AttendanceLogRepository;
import com.dtc.cwms.repository.OvertimeEntryRepository;
import com.dtc.cwms.repository.SiteRepository;
import com.dtc.cwms.repository.WorkerRepository;
import com.dtc.cwms.service.AttendanceService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AttendanceServiceImpl implements AttendanceService {

    private static final Logger log = LogManager.getLogger(AttendanceServiceImpl.class);

    private static final BigDecimal STANDARD_HOURS = new BigDecimal("8");
    private static final BigDecimal OT_RATE_1_5X = new BigDecimal("1.5");
    private static final BigDecimal OT_RATE_2X = new BigDecimal("2.0");
    private static final BigDecimal OT_TIER_LIMIT = new BigDecimal("2");
    private static final BigDecimal MONTHLY_OT_CAP = new BigDecimal("60");
    private static final BigDecimal SHIFT_FLAG_THRESHOLD = new BigDecimal("16");
    private static final String REDIS_KEY_PREFIX = "cwms:active:worker:";

    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private SiteRepository siteRepository;
    @Autowired
    private AttendanceLogRepository attendanceLogRepository;
    @Autowired
    private OvertimeEntryRepository overtimeEntryRepository;
    @Autowired
    private RedisTemplate<String, ActiveWorkerDTO> redisTemplate;

    @Override
    @Transactional
    public AttendanceDTO clockIn(ClockInRequest request) {
        Worker worker = workerRepository.findById(request.getWorkerId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found: " + request.getWorkerId()));
        if (!Boolean.TRUE.equals(worker.getActive())) {
            throw new BusinessException("Worker '" + worker.getName() + "' is not active");
        }

        Site site = siteRepository.findById(request.getSiteId())
                .orElseThrow(() -> new ResourceNotFoundException("Site not found: " + request.getSiteId()));
        if (!Boolean.TRUE.equals(site.getActive())) {
            throw new BusinessException("Site '" + site.getSiteName() + "' is not active");
        }

        attendanceLogRepository.findActiveByWorkerId(worker.getId()).ifPresent(existing -> {
            throw new ConflictException("Worker '" + worker.getName() + "' is already clocked in at site: "
                    + existing.getSite().getSiteName());
        });

        LocalDateTime now = LocalDateTime.now();
        AttendanceLog attendanceLog = new AttendanceLog();
        attendanceLog.setWorker(worker);
        attendanceLog.setSite(site);
        attendanceLog.setClockIn(now);
        attendanceLog = attendanceLogRepository.save(attendanceLog);

        storeInRedis(worker, site, attendanceLog, now);

        return toDto(attendanceLog);
    }

    @Override
    @Transactional
    public AttendanceDTO clockOut(ClockOutRequest request) {
        AttendanceLog attendanceLog = attendanceLogRepository.findActiveByWorkerId(request.getWorkerId())
                .orElseThrow(() -> new BusinessException("Worker is not currently clocked in"));

        LocalDateTime clockOutTime = LocalDateTime.now();
        attendanceLog.setClockOut(clockOutTime);

        BigDecimal totalHours = BigDecimal.valueOf(
                Duration.between(attendanceLog.getClockIn(), clockOutTime).toMinutes())
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        attendanceLog.setTotalHours(totalHours);

        if (totalHours.compareTo(SHIFT_FLAG_THRESHOLD) > 0) {
            attendanceLog.setFlagged(true);
        }

        if (totalHours.compareTo(STANDARD_HOURS) > 0) {
            BigDecimal rawOvertimeHours = totalHours.subtract(STANDARD_HOURS);

            int year = attendanceLog.getClockIn().getYear();
            int month = attendanceLog.getClockIn().getMonthValue();
            BigDecimal existingOtThisMonth = attendanceLogRepository
                    .sumOvertimeHoursForMonth(request.getWorkerId(), year, month);

            BigDecimal remainingCap = MONTHLY_OT_CAP.subtract(existingOtThisMonth);
            BigDecimal cappedOvertimeHours = rawOvertimeHours.min(remainingCap.max(BigDecimal.ZERO));

            attendanceLog.setOvertimeHours(cappedOvertimeHours);
            attendanceLogRepository.save(attendanceLog);

            if (cappedOvertimeHours.compareTo(BigDecimal.ZERO) > 0) {
                createOvertimeEntry(attendanceLog, cappedOvertimeHours);
            }
        } else {
            attendanceLogRepository.save(attendanceLog);
        }

        removeFromRedis(request.getWorkerId());

        return toDto(attendanceLog);
    }

    @Override
    public List<ActiveWorkerDTO> getActiveWorkers() {
        try {
            Set<String> keys = redisTemplate.keys(REDIS_KEY_PREFIX + "*");
            if (keys == null || keys.isEmpty()) return List.of();
            return keys.stream()
                    .map(key -> redisTemplate.opsForValue().get(key))
                    .filter(v -> v != null)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("[Redis] Failed to read active workers from Redis: {} — returning empty list", e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public PagedResponse<AttendanceDTO> getAttendanceLogs(Long workerId, Long siteId,
                                                          LocalDateTime from, LocalDateTime to,
                                                          Pageable pageable) {
        Page<AttendanceDTO> page = attendanceLogRepository
                .findLogsFiltered(workerId, siteId, from, to, pageable)
                .map(this::toDto);
        return PagedResponse.from(page);
    }

    // --- Redis helpers ---

    private void storeInRedis(Worker worker, Site site, AttendanceLog attendanceLog, LocalDateTime clockIn) {
        try {
            ActiveWorkerDTO dto = new ActiveWorkerDTO(
                    worker.getId(),
                    worker.getName(),
                    worker.getDesignation(),
                    site.getId(),
                    site.getSiteName(),
                    attendanceLog.getId(),
                    clockIn
            );
            String key = REDIS_KEY_PREFIX + worker.getId();
            redisTemplate.opsForValue().set(key, dto, 16, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("[Redis] Failed to store active worker in Redis: {}", e.getMessage());
            // LF-202: Graceful degradation — clock-in still succeeds
        }
    }

    private void removeFromRedis(Long workerId) {
        try {
            redisTemplate.delete(REDIS_KEY_PREFIX + workerId);
        } catch (Exception e) {
            log.warn("[Redis] Failed to remove active worker from Redis: {}", e.getMessage());
        }
    }

    // --- Overtime calculation ---

    private void createOvertimeEntry(AttendanceLog attendanceLog, BigDecimal overtimeHours) {
        Worker worker = attendanceLog.getWorker();
        BigDecimal dailyRate = worker.getDailyWageRate();
        BigDecimal hourlyRate = dailyRate.divide(STANDARD_HOURS, 4, RoundingMode.HALF_UP);

        BigDecimal amount;
        BigDecimal effectiveRate;

        if (overtimeHours.compareTo(OT_TIER_LIMIT) <= 0) {
            amount = hourlyRate.multiply(OT_RATE_1_5X).multiply(overtimeHours)
                    .setScale(2, RoundingMode.HALF_UP);
            effectiveRate = hourlyRate.multiply(OT_RATE_1_5X).setScale(2, RoundingMode.HALF_UP);
        } else {
            BigDecimal tier1Amount = hourlyRate.multiply(OT_RATE_1_5X).multiply(OT_TIER_LIMIT);
            BigDecimal tier2Hours = overtimeHours.subtract(OT_TIER_LIMIT);
            BigDecimal tier2Amount = hourlyRate.multiply(OT_RATE_2X).multiply(tier2Hours);
            amount = tier1Amount.add(tier2Amount).setScale(2, RoundingMode.HALF_UP);
            effectiveRate = amount.divide(overtimeHours, 2, RoundingMode.HALF_UP);
        }

        OvertimeEntry entry = new OvertimeEntry();
        entry.setWorker(worker);
        entry.setAttendanceLog(attendanceLog);
        entry.setOvertimeDate(attendanceLog.getClockIn().toLocalDate());
        entry.setOvertimeHours(overtimeHours);
        entry.setOvertimeRate(effectiveRate);
        entry.setAmount(amount);

        overtimeEntryRepository.save(entry);
    }

    // --- Mapping ---

    private AttendanceDTO toDto(AttendanceLog a) {
        AttendanceDTO dto = new AttendanceDTO();
        dto.setId(a.getId());
        dto.setWorkerId(a.getWorker().getId());
        dto.setWorkerName(a.getWorker().getName());
        dto.setWorkerDesignation(a.getWorker().getDesignation());
        dto.setSiteId(a.getSite().getId());
        dto.setSiteName(a.getSite().getSiteName());
        dto.setSiteLocation(a.getSite().getLocation());
        dto.setClockIn(a.getClockIn());
        dto.setClockOut(a.getClockOut());
        dto.setTotalHours(a.getTotalHours());
        dto.setOvertimeHours(a.getOvertimeHours());
        dto.setFlagged(a.getFlagged());
        return dto;
    }
}
