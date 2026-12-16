package com.fiberdesk.api.dto;

import com.fiberdesk.api.entity.CompanySetting;

import java.time.LocalDateTime;

public record CompanySettingResource(
        Long id,
        Long companyId,
        String timezone,
        String locale,
        String currency,
        Boolean emailNotifications,
        Boolean incidentNotifications,
        Boolean installationNotifications,
        Integer defaultInstallationDuration,
        Integer incidentResponseHours,
        Boolean requireTechnicianAssignment,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static CompanySettingResource from(CompanySetting setting) {
        return new CompanySettingResource(
                setting.getId(),
                setting.getCompanyId(),
                setting.getTimezone(),
                setting.getLocale(),
                setting.getCurrency(),
                setting.getEmailNotifications(),
                setting.getIncidentNotifications(),
                setting.getInstallationNotifications(),
                setting.getDefaultInstallationDuration(),
                setting.getIncidentResponseHours(),
                setting.getRequireTechnicianAssignment(),
                setting.getCreatedAt(),
                setting.getUpdatedAt()
        );
    }
}
