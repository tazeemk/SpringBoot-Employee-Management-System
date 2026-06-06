package com.dtc.cwms.repository;

import com.dtc.cwms.entity.AttendanceLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface AttendanceLogRepository extends JpaRepository<AttendanceLog, Long> {

    // LF-203: EntityGraph to prevent N+1 on pagination
    @EntityGraph(attributePaths = {"worker", "site"})
    @Query("SELECT a FROM AttendanceLog a WHERE " +
           "(:workerId IS NULL OR a.worker.id = :workerId) AND " +
           "(:siteId IS NULL OR a.site.id = :siteId) AND " +
           "(:from IS NULL OR a.clockIn >= :from) AND " +
           "(:to IS NULL OR a.clockIn <= :to)")
    Page<AttendanceLog> findLogsFiltered(@Param("workerId") Long workerId,
                                          @Param("siteId") Long siteId,
                                          @Param("from") LocalDateTime from,
                                          @Param("to") LocalDateTime to,
                                          Pageable pageable);

    // Check active clock-in (no clock-out yet)
    @Query("SELECT a FROM AttendanceLog a WHERE a.worker.id = :workerId AND a.clockOut IS NULL")
    Optional<AttendanceLog> findActiveByWorkerId(@Param("workerId") Long workerId);

    // Check if worker already clocked in today on same site
    @Query("SELECT COUNT(a) > 0 FROM AttendanceLog a WHERE a.worker.id = :workerId " +
           "AND a.site.id = :siteId AND a.clockIn >= :startOfDay AND a.clockOut IS NULL")
    boolean existsActiveClockIn(@Param("workerId") Long workerId,
                                 @Param("siteId") Long siteId,
                                 @Param("startOfDay") LocalDateTime startOfDay);

    // Monthly overtime sum for cap calculation
    @Query("SELECT COALESCE(SUM(a.overtimeHours), 0) FROM AttendanceLog a " +
           "WHERE a.worker.id = :workerId " +
           "AND FUNCTION('YEAR', a.clockIn) = :year " +
           "AND FUNCTION('MONTH', a.clockIn) = :month")
    java.math.BigDecimal sumOvertimeHoursForMonth(@Param("workerId") Long workerId,
                                                   @Param("year") int year,
                                                   @Param("month") int month);
}
