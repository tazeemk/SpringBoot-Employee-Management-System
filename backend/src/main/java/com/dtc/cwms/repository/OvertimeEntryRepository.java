package com.dtc.cwms.repository;

import com.dtc.cwms.entity.OvertimeEntry;
import com.dtc.cwms.entity.OvertimeEntry.SettlementStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface OvertimeEntryRepository extends JpaRepository<OvertimeEntry, Long> {

    @EntityGraph(attributePaths = {"worker", "attendanceLog"})
    @Query("SELECT o FROM OvertimeEntry o WHERE o.worker.id = :workerId " +
           "AND FUNCTION('YEAR', o.overtimeDate) = :year " +
           "AND FUNCTION('MONTH', o.overtimeDate) = :month")
    List<OvertimeEntry> findByWorkerAndMonth(@Param("workerId") Long workerId,
                                              @Param("year") int year,
                                              @Param("month") int month);

    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM OvertimeEntry o " +
           "WHERE (:workerId IS NULL OR o.worker.id = :workerId) " +
           "AND FUNCTION('YEAR', o.overtimeDate) = :year " +
           "AND FUNCTION('MONTH', o.overtimeDate) = :month")
    BigDecimal sumAmountByWorkerAndMonth(@Param("workerId") Long workerId,
                                         @Param("year") int year,
                                         @Param("month") int month);

    @EntityGraph(attributePaths = {"worker", "attendanceLog"})
    @Query("SELECT o FROM OvertimeEntry o WHERE o.worker.id = :workerId " +
           "AND o.settlementStatus = :status " +
           "AND FUNCTION('YEAR', o.overtimeDate) = :year " +
           "AND FUNCTION('MONTH', o.overtimeDate) = :month")
    List<OvertimeEntry> findPendingByWorkerAndMonth(@Param("workerId") Long workerId,
                                                    @Param("status") SettlementStatus status,
                                                    @Param("year") int year,
                                                    @Param("month") int month);

    boolean existsByWorkerIdAndOvertimeDateBetweenAndSettlementStatus(
            Long workerId, LocalDate from, LocalDate to, SettlementStatus status);
}
