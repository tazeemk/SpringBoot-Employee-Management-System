package com.dtc.cwms.controller;

import com.dtc.cwms.dto.SiteDTO;
import com.dtc.cwms.service.SiteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sites")
public class SiteController {

    @Autowired
    private SiteService siteService;

    @GetMapping
    public ResponseEntity<List<SiteDTO>> getAll() {
        return ResponseEntity.ok(siteService.getAll());
    }

    @GetMapping("/active")
    public ResponseEntity<List<SiteDTO>> getActive() {
        return ResponseEntity.ok(siteService.getActiveSites());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SiteDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(siteService.getById(id));
    }

    @PostMapping
    public ResponseEntity<SiteDTO> create(@Valid @RequestBody SiteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(siteService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SiteDTO> update(@PathVariable Long id, @Valid @RequestBody SiteDTO dto) {
        return ResponseEntity.ok(siteService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        siteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
