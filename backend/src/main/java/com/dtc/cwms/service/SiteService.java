package com.dtc.cwms.service;

import com.dtc.cwms.dto.SiteDTO;

import java.util.List;

public interface SiteService {
    SiteDTO create(SiteDTO dto);
    SiteDTO update(Long id, SiteDTO dto);
    void delete(Long id);
    SiteDTO getById(Long id);
    List<SiteDTO> getAll();
    List<SiteDTO> getActiveSites();
}
