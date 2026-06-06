package com.dtc.cwms.controller;

import com.dtc.cwms.dto.OvertimeSummaryDTO;
import com.dtc.cwms.dto.SettlementResultDTO;
import com.dtc.cwms.service.OvertimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/overtime")
public class OvertimeController {

    @Autowired
    private OvertimeService overtimeService;

    @GetMapping("/summary/{workerId}")
    public ResponseEntity<OvertimeSummaryDTO> getSummary(
            @PathVariable Long workerId,
            @RequestParam(defaultValue = "0") int year,
            @RequestParam(defaultValue = "0") int month) {
        LocalDate now = LocalDate.now();
        int y = year == 0 ? now.getYear() : year;
        int m = month == 0 ? now.getMonthValue() : month;
        return ResponseEntity.ok(overtimeService.getSummary(workerId, y, m));
    }

    @PostMapping("/settle/{workerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PAYROLL')")
    public ResponseEntity<SettlementResultDTO> settle(
            @PathVariable Long workerId,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(overtimeService.settle(workerId, year, month));
    }
}
