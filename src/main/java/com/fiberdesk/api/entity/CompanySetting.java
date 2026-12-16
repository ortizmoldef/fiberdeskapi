package com.fiberdesk.api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "company_settings")
public class CompanySetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false, unique = true)
    private Long companyId;

    @Column(nullable = false)
    private String timezone = "Europe/Madrid";

    @Column(nullable = false)
    private String locale = "es";

    @Column(nullable = false, length = 3)
    private String currency = "EUR";

    @Column(name = "email_notifications", nullable = false)
    private Boolean emailNotifications = true;

    @Column(name = "incident_notifications", nullable = false)
    private Boolean incidentNotifications = true;

    @Column(name = "installation_notifications", nullable = false)
    private Boolean installationNotifications = true;

    @Column(name = "default_installation_duration", nullable = false)
    private Integer defaultInstallationDuration = 60;

    @Column(name = "incident_response_hours", nullable = false)
    private Integer incidentResponseHours = 24;

    @Column(name = "require_technician_assignment", nullable = false)
    private Boolean requireTechnicianAssignment = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public CompanySetting() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Boolean getEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(Boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    public Boolean getIncidentNotifications() {
        return incidentNotifications;
    }

    public void setIncidentNotifications(Boolean incidentNotifications) {
        this.incidentNotifications = incidentNotifications;
    }

    public Boolean getInstallationNotifications() {
        return installationNotifications;
    }

    public void setInstallationNotifications(Boolean installationNotifications) {
        this.installationNotifications = installationNotifications;
    }

    public Integer getDefaultInstallationDuration() {
        return defaultInstallationDuration;
    }

    public void setDefaultInstallationDuration(Integer defaultInstallationDuration) {
        this.defaultInstallationDuration = defaultInstallationDuration;
    }

    public Integer getIncidentResponseHours() {
        return incidentResponseHours;
    }

    public void setIncidentResponseHours(Integer incidentResponseHours) {
        this.incidentResponseHours = incidentResponseHours;
    }

    public Boolean getRequireTechnicianAssignment() {
        return requireTechnicianAssignment;
    }

    public void setRequireTechnicianAssignment(Boolean requireTechnicianAssignment) {
        this.requireTechnicianAssignment = requireTechnicianAssignment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
