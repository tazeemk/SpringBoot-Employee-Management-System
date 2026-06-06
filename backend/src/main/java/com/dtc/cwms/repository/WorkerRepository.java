package com.dtc.cwms.repository;

import com.dtc.cwms.entity.Worker;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkerRepository extends JpaRepository<Worker, Long> {

    Optional<Worker> findByPhone(String phone);

    List<Worker> findByActiveTrue();

    @Query("SELECT w FROM Worker w WHERE " +
           "(:name IS NULL OR LOWER(w.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:designation IS NULL OR w.designation = :designation) AND " +
           "(:active IS NULL OR w.active = :active)")
    Page<Worker> searchWorkers(@Param("name") String name,
                                @Param("designation") String designation,
                                @Param("active") Boolean active,
                                Pageable pageable);
}
