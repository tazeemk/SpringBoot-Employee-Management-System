package com.dtc.cwms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

@Entity
@Table(name = "sites", indexes = {
        @Index(name = "idx_site_active", columnList = "active"),
        @Index(name = "idx_site_name", columnList = "site_name")
})
public class Site {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Site name is required")
    @Size(max = 150)
    @Column(name = "site_name", nullable = false, unique = true, length = 150)
    private String siteName;

    @NotBlank(message = "Location is required")
    @Size(max = 255)
    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "site", fetch = FetchType.LAZY)
    private List<AttendanceLog> attendanceLogs;

    public Site() {}

    public Site(Long id, String siteName, String location, Boolean active, List<AttendanceLog> attendanceLogs) {
        this.id = id;
        this.siteName = siteName;
        this.location = location;
        this.active = active;
        this.attendanceLogs = attendanceLogs;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public List<AttendanceLog> getAttendanceLogs() { return attendanceLogs; }
    public void setAttendanceLogs(List<AttendanceLog> attendanceLogs) { this.attendanceLogs = attendanceLogs; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Site)) return false;
        Site that = (Site) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() { return getClass().hashCode(); }

    @Override
    public String toString() {
        return "Site{id=" + id + ", siteName='" + siteName + "', active=" + active + "}";
    }
}
