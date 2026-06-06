package com.dtc.cwms.service;

import com.dtc.cwms.dto.PagedResponse;
import com.dtc.cwms.dto.WorkerDTO;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WorkerService {
    WorkerDTO create(WorkerDTO dto);
    WorkerDTO update(Long id, WorkerDTO dto);
    void delete(Long id);
    WorkerDTO getById(Long id);
    List<WorkerDTO> getAll();
    PagedResponse<WorkerDTO> search(String name, String designation, Boolean active, Pageable pageable);
}
