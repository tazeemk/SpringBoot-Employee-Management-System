package com.dtc.cwms.service.impl;

import com.dtc.cwms.dto.OvertimeEntryDTO;
import com.dtc.cwms.dto.OvertimeSummaryDTO;
import com.dtc.cwms.dto.SettlementResultDTO;
import com.dtc.cwms.entity.OvertimeEntry;
import com.dtc.cwms.entity.OvertimeEntry.SettlementStatus;
import com.dtc.cwms.entity.Worker;
import com.dtc.cwms.event.OvertimeSettledEvent;
import com.dtc.cwms.exception.BusinessException;
import com.dtc.cwms.exception.ResourceNotFoundException;
import com.dtc.cwms.repository.OvertimeEntryRepository;
import com.dtc.cwms.repository.WorkerRepository;
import com.dtc.cwms.service.OvertimeService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class OvertimeServiceImpl implements OvertimeService {

    private static final Logger log = LogManager.getLogger(OvertimeServiceImpl.class);

    @Autowired
    private OvertimeEntryRepository overtimeEntryRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public OvertimeSummaryDTO getSummary(Long workerId, int year, int month) {
        Worker worker = findWorkerOrThrow(workerId);
        List<OvertimeEntry> entries = overtimeEntryRepository.findByWorkerAndMonth(workerId, year, month);

        BigDecimal totalHours = entries.stream()
                .map(OvertimeEntry::getOvertimeHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAmount = entries.stream()
                .map(OvertimeEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        SettlementStatus overallStatus = entries.isEmpty() ? SettlementStatus.PENDING :
                entries.stream().allMatch(e -> e.getSettlementStatus() == SettlementStatus.SETTLED)
                        ? SettlementStatus.SETTLED : SettlementStatus.PENDING;

        OvertimeSummaryDTO dto = new OvertimeSummaryDTO();
        dto.setWorkerId(workerId);
        dto.setWorkerName(worker.getName());
        dto.setYear(year);
        dto.setMonth(month);
        dto.setTotalOvertimeHours(totalHours);
        dto.setTotalAmount(totalAmount);
        dto.setOverallStatus(overallStatus);
        dto.setEntries(entries.stream().map(this::toDto).collect(Collectors.toList()));
        return dto;
    }

    @Override
    @Transactional
    public SettlementResultDTO settle(Long workerId, int year, int month) {
        Worker worker = findWorkerOrThrow(workerId);

        LocalDate now = LocalDate.now();
        if (year == now.getYear() && month == now.getMonthValue()) {
            throw new BusinessException("Cannot settle the current month. Settlement is only allowed for previous months.");
        }

        List<OvertimeEntry> pendingEntries = overtimeEntryRepository
                .findPendingByWorkerAndMonth(workerId, SettlementStatus.PENDING, year, month);

        if (pendingEntries.isEmpty()) {
            throw new BusinessException("No pending overtime entries found for worker "
                    + worker.getName() + " for " + year + "/" + month);
        }

        pendingEntries.forEach(e -> {
            if (e.getSettlementStatus() == SettlementStatus.SETTLED) {
                throw new BusinessException("Entry " + e.getId() + " is already settled and cannot be modified");
            }
        });

        BigDecimal totalPayout = BigDecimal.ZERO;
        List<Long> settledIds = new ArrayList<>();

        for (OvertimeEntry entry : pendingEntries) {
            entry.setSettlementStatus(SettlementStatus.SETTLED);
            overtimeEntryRepository.save(entry);
            totalPayout = totalPayout.add(entry.getAmount());
            settledIds.add(entry.getId());
        }

        eventPublisher.publishEvent(
                new OvertimeSettledEvent(workerId, worker.getName(), year, month, settledIds, totalPayout));

        SettlementResultDTO result = new SettlementResultDTO();
        result.setWorkerId(workerId);
        result.setWorkerName(worker.getName());
        result.setYear(year);
        result.setMonth(month);
        result.setEntriesSettled(pendingEntries.size());
        result.setTotalPayout(totalPayout);
        result.setMessage("Successfully settled " + pendingEntries.size() + " overtime entries");
        return result;
    }

    private Worker findWorkerOrThrow(Long workerId) {
        return workerRepository.findById(workerId)
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found: " + workerId));
    }

    private OvertimeEntryDTO toDto(OvertimeEntry e) {
        OvertimeEntryDTO dto = new OvertimeEntryDTO();
        dto.setId(e.getId());
        dto.setWorkerId(e.getWorker().getId());
        dto.setWorkerName(e.getWorker().getName());
        dto.setAttendanceLogId(e.getAttendanceLog().getId());
        dto.setOvertimeDate(e.getOvertimeDate());
        dto.setOvertimeHours(e.getOvertimeHours());
        dto.setOvertimeRate(e.getOvertimeRate());
        dto.setAmount(e.getAmount());
        dto.setSettlementStatus(e.getSettlementStatus());
        return dto;
    }
}
