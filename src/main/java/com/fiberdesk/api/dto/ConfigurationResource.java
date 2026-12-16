package com.fiberdesk.api.dto;

public record ConfigurationResource(
        CompanyResource company,
        CompanySettingResource settings
) {}
