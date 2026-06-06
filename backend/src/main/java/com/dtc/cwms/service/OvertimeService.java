package com.dtc.cwms.service;

import com.dtc.cwms.dto.OvertimeSummaryDTO;
import com.dtc.cwms.dto.SettlementResultDTO;

public interface OvertimeService {
    OvertimeSummaryDTO getSummary(Long workerId, int year, int month);
    SettlementResultDTO settle(Long workerId, int year, int month);
}
