
package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.ConfigurationResource;
import com.fiberdesk.api.dto.CompanyResource;
import com.fiberdesk.api.dto.CompanySettingResource;
import com.fiberdesk.api.dto.UpdateCompanyRequest;
import com.fiberdesk.api.dto.UpdateCompanySettingRequest;
import com.fiberdesk.api.entity.Company;
import com.fiberdesk.api.entity.CompanySetting;
import com.fiberdesk.api.exception.ResourceNotFoundException;
import com.fiberdesk.api.repository.CompanyRepository;
import com.fiberdesk.api.repository.CompanySettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ConfigurationService {

    private final CompanyRepository companyRepository;
    private final CompanySettingRepository companySettingRepository;
    private final AuditService auditService;

    public ConfigurationService(
            CompanyRepository companyRepository,
            CompanySettingRepository companySettingRepository,
            AuditService auditService
    ) {
        this.companyRepository = companyRepository;
        this.companySettingRepository = companySettingRepository;
        this.auditService = auditService;
    }

    @Transactional
    public ConfigurationResource getConfiguration(Long companyId) {
        Company company = getCompany(companyId);
        CompanySetting settings = getOrCreateSettings(companyId);

        return new ConfigurationResource(
                CompanyResource.from(company),
                CompanySettingResource.from(settings)
        );
    }

    @Transactional
    public Company updateCompany(
            Long companyId,
            UpdateCompanyRequest request
    ) {
        Company company = getCompany(companyId);

        Map<String, Object> oldValues = getCompanyValues(company);

        company.setName(request.name());
        company.setTaxId(request.taxId());
        company.setEmail(request.email());
        company.setPhone(request.phone());
        company.setAddress(request.address());
        company.setUpdatedAt(LocalDateTime.now());

        Company updatedCompany = companyRepository.save(company);

        Map<String, Object> newValues = getCompanyValues(updatedCompany);

        auditService.log(
                "updated",
                "configuration",
                "Se han actualizado los datos de la empresa " + updatedCompany.getName() + ".",
                "Company",
                updatedCompany.getId(),
                oldValues,
                newValues
        );

        return updatedCompany;
    }

    @Transactional
    public CompanySetting updateSettings(
            Long companyId,
            UpdateCompanySettingRequest request
    ) {
        CompanySetting settings = getOrCreateSettings(companyId);

        Map<String, Object> oldValues = getSettingsValues(settings);

        settings.setTimezone(request.timezone());
        settings.setLocale(request.locale());
        settings.setCurrency(request.currency());
        settings.setEmailNotifications(request.emailNotifications());
        settings.setIncidentNotifications(request.incidentNotifications());
        settings.setInstallationNotifications(request.installationNotifications());
        settings.setDefaultInstallationDuration(
                request.defaultInstallationDuration()
        );
        settings.setIncidentResponseHours(request.incidentResponseHours());
        settings.setRequireTechnicianAssignment(
                request.requireTechnicianAssignment()
        );
        settings.setUpdatedAt(LocalDateTime.now());

        CompanySetting updatedSettings = companySettingRepository.save(settings);

        Map<String, Object> newValues = getSettingsValues(updatedSettings);

        auditService.log(
                "updated",
                "configuration",
                "Se han actualizado los ajustes de configuración de la empresa.",
                "CompanySetting",
                updatedSettings.getId(),
                oldValues,
                newValues
        );

        return updatedSettings;
    }

    private Map<String, Object> getCompanyValues(Company company) {
        Map<String, Object> values = new LinkedHashMap<>();

        values.put("name", company.getName());
        values.put("taxId", company.getTaxId());
        values.put("email", company.getEmail());
        values.put("phone", company.getPhone());
        values.put("address", company.getAddress());

        return values;
    }

    private Map<String, Object> getSettingsValues(CompanySetting settings) {
        Map<String, Object> values = new LinkedHashMap<>();

        values.put("timezone", settings.getTimezone());
        values.put("locale", settings.getLocale());
        values.put("currency", settings.getCurrency());
        values.put("emailNotifications", settings.getEmailNotifications());
        values.put("incidentNotifications", settings.getIncidentNotifications());
        values.put("installationNotifications", settings.getInstallationNotifications());
        values.put(
                "defaultInstallationDuration",
                settings.getDefaultInstallationDuration()
        );
        values.put("incidentResponseHours", settings.getIncidentResponseHours());
        values.put(
                "requireTechnicianAssignment",
                settings.getRequireTechnicianAssignment()
        );

        return values;
    }

    private Company getCompany(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Empresa no encontrada."
                ));
    }

    private CompanySetting getOrCreateSettings(Long companyId) {
        return companySettingRepository.findByCompanyId(companyId)
                .orElseGet(() -> {
                    CompanySetting settings = new CompanySetting();

                    settings.setCompanyId(companyId);
                    settings.setCreatedAt(LocalDateTime.now());
                    settings.setUpdatedAt(LocalDateTime.now());

                    return companySettingRepository.save(settings);
                });
    }
}
