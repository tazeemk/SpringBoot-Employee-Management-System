package com.dtc.cwms.service.impl;

import com.dtc.cwms.dto.SiteDTO;
import com.dtc.cwms.entity.Site;
import com.dtc.cwms.exception.ConflictException;
import com.dtc.cwms.exception.ResourceNotFoundException;
import com.dtc.cwms.repository.SiteRepository;
import com.dtc.cwms.service.SiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SiteServiceImpl implements SiteService {

    @Autowired
    private SiteRepository siteRepository;

    @Override
    @Transactional
    public SiteDTO create(SiteDTO dto) {
        siteRepository.findBySiteName(dto.getSiteName()).ifPresent(s -> {
            throw new ConflictException("Site with name '" + dto.getSiteName() + "' already exists");
        });
        Site site = new Site();
        site.setSiteName(dto.getSiteName());
        site.setLocation(dto.getLocation());
        site.setActive(dto.getActive() != null ? dto.getActive() : true);
        return toDto(siteRepository.save(site));
    }

    @Override
    @Transactional
    public SiteDTO update(Long id, SiteDTO dto) {
        Site site = findOrThrow(id);
        if (siteRepository.existsBySiteNameAndIdNot(dto.getSiteName(), id)) {
            throw new ConflictException("Site name '" + dto.getSiteName() + "' is already taken");
        }
        site.setSiteName(dto.getSiteName());
        site.setLocation(dto.getLocation());
        if (dto.getActive() != null) site.setActive(dto.getActive());
        return toDto(siteRepository.save(site));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Site site = findOrThrow(id);
        site.setActive(false);
        siteRepository.save(site);
    }

    @Override
    public SiteDTO getById(Long id) {
        return toDto(findOrThrow(id));
    }

    @Override
    public List<SiteDTO> getAll() {
        return siteRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public List<SiteDTO> getActiveSites() {
        return siteRepository.findByActiveTrue().stream().map(this::toDto).collect(Collectors.toList());
    }

    private Site findOrThrow(Long id) {
        return siteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Site not found with id: " + id));
    }

    private SiteDTO toDto(Site s) {
        SiteDTO dto = new SiteDTO();
        dto.setId(s.getId());
        dto.setSiteName(s.getSiteName());
        dto.setLocation(s.getLocation());
        dto.setActive(s.getActive());
        return dto;
    }
}
