package com.dtc.cwms.event;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SettlementEventListener {

    private static final Logger log = LogManager.getLogger(SettlementEventListener.class);

    // LF-204: @TransactionalEventListener(AFTER_COMMIT) — fires only after successful commit
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOvertimeSettled(OvertimeSettledEvent event) {
        log.info("[SETTLEMENT] Worker '{}' (id={}) overtime settled for {}/{} — {} entries, total payout: {}",
                event.getWorkerName(), event.getWorkerId(),
                event.getYear(), event.getMonth(),
                event.getSettledEntryIds().size(),
                event.getTotalPayout());
        // Hook point: send notifications, trigger payroll export, audit log, etc.
    }
}
