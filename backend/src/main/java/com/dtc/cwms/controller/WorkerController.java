package com.dtc.cwms.controller;

import com.dtc.cwms.dto.PagedResponse;
import com.dtc.cwms.dto.WorkerDTO;
import com.dtc.cwms.service.WorkerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workers")
public class WorkerController {

    @Autowired
    private WorkerService workerService;

    @GetMapping
    public ResponseEntity<List<WorkerDTO>> getAll() {
        return ResponseEntity.ok(workerService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkerDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(workerService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<WorkerDTO>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String designation,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        return ResponseEntity.ok(workerService.search(name, designation, active,
                PageRequest.of(page, size, Sort.by(sortBy))));
    }

    @PostMapping
    public ResponseEntity<WorkerDTO> create(@Valid @RequestBody WorkerDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workerService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkerDTO> update(@PathVariable Long id, @Valid @RequestBody WorkerDTO dto) {
        return ResponseEntity.ok(workerService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
