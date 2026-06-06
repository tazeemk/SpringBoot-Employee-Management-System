package com.dtc.cwms.repository;

import com.dtc.cwms.entity.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SiteRepository extends JpaRepository<Site, Long> {

    List<Site> findByActiveTrue();

    Optional<Site> findBySiteName(String siteName);

    boolean existsBySiteNameAndIdNot(String siteName, Long id);
}
