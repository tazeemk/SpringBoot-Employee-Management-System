package com.dtc.cwms.service.impl;

import com.dtc.cwms.dto.PagedResponse;
import com.dtc.cwms.dto.WorkerDTO;
import com.dtc.cwms.entity.Worker;
import com.dtc.cwms.exception.ConflictException;
import com.dtc.cwms.exception.ResourceNotFoundException;
import com.dtc.cwms.repository.WorkerRepository;
import com.dtc.cwms.service.WorkerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class WorkerServiceImpl implements WorkerService {

    @Autowired
    private WorkerRepository workerRepository;

    @Override
    @Transactional
    public WorkerDTO create(WorkerDTO dto) {
        workerRepository.findByPhone(dto.getPhone()).ifPresent(w -> {
            throw new ConflictException("Worker with phone " + dto.getPhone() + " already exists");
        });
        Worker worker = toEntity(dto);
        worker.setActive(dto.getActive() != null ? dto.getActive() : true);
        return toDto(workerRepository.save(worker));
    }

    @Override
    @Transactional
    public WorkerDTO update(Long id, WorkerDTO dto) {
        Worker worker = findOrThrow(id);
        workerRepository.findByPhone(dto.getPhone())
                .filter(w -> !w.getId().equals(id))
                .ifPresent(w -> {
                    throw new ConflictException("Phone " + dto.getPhone() + " is already used by another worker");
                });
        worker.setName(dto.getName());
        worker.setPhone(dto.getPhone());
        worker.setDesignation(dto.getDesignation());
        worker.setDailyWageRate(dto.getDailyWageRate());
        if (dto.getActive() != null) worker.setActive(dto.getActive());
        return toDto(workerRepository.save(worker));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Worker worker = findOrThrow(id);
        worker.setActive(false);
        workerRepository.save(worker);
    }

    @Override
    public WorkerDTO getById(Long id) {
        return toDto(findOrThrow(id));
    }

    @Override
    public List<WorkerDTO> getAll() {
        return workerRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public PagedResponse<WorkerDTO> search(String name, String designation, Boolean active, Pageable pageable) {
        return PagedResponse.from(workerRepository.searchWorkers(name, designation, active, pageable)
                .map(this::toDto));
    }

    private Worker findOrThrow(Long id) {
        return workerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found with id: " + id));
    }

    private WorkerDTO toDto(Worker w) {
        WorkerDTO dto = new WorkerDTO();
        dto.setId(w.getId());
        dto.setName(w.getName());
        dto.setPhone(w.getPhone());
        dto.setDesignation(w.getDesignation());
        dto.setDailyWageRate(w.getDailyWageRate());
        dto.setActive(w.getActive());
        return dto;
    }

    private Worker toEntity(WorkerDTO dto) {
        Worker worker = new Worker();
        worker.setName(dto.getName());
        worker.setPhone(dto.getPhone());
        worker.setDesignation(dto.getDesignation());
        worker.setDailyWageRate(dto.getDailyWageRate());
        return worker;
    }
}
