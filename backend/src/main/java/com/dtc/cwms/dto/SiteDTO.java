package com.dtc.cwms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SiteDTO {

    private Long id;

    @NotBlank(message = "Site name is required")
    @Size(max = 150)
    private String siteName;

    @NotBlank(message = "Location is required")
    private String location;

    private Boolean active;

    public SiteDTO() {}

    public SiteDTO(Long id, String siteName, String location, Boolean active) {
        this.id = id;
        this.siteName = siteName;
        this.location = location;
        this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
