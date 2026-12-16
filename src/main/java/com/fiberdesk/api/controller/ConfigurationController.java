package com.fiberdesk.api.controller;

import com.fiberdesk.api.dto.ConfigurationResource;
import com.fiberdesk.api.dto.CompanyResource;
import com.fiberdesk.api.dto.CompanySettingResource;
import com.fiberdesk.api.dto.UpdateCompanyRequest;
import com.fiberdesk.api.dto.UpdateCompanySettingRequest;
import com.fiberdesk.api.security.SecurityUtils;
import com.fiberdesk.api.service.ConfigurationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/configuration")
public class ConfigurationController {

    private final ConfigurationService configurationService;
    private final SecurityUtils securityUtils;

    public ConfigurationController(
            ConfigurationService configurationService,
            SecurityUtils securityUtils
    ) {
        this.configurationService = configurationService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('settings.view')")
    public ConfigurationResource getConfiguration() {
        Long companyId = securityUtils.getCurrentCompanyId();

        return configurationService.getConfiguration(companyId);
    }

    @PutMapping("/company")
    @PreAuthorize("hasAuthority('settings.manage')")
    public CompanyResource updateCompany(
            @Valid @RequestBody UpdateCompanyRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        return CompanyResource.from(
                configurationService.updateCompany(companyId, request)
        );
    }

    @PutMapping("/settings")
    @PreAuthorize("hasAuthority('settings.manage')")
    public CompanySettingResource updateSettings(
            @Valid @RequestBody UpdateCompanySettingRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        return CompanySettingResource.from(
                configurationService.updateSettings(companyId, request)
        );
    }
}
