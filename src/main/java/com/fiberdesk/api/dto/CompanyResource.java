package com.fiberdesk.api.dto;

import com.fiberdesk.api.entity.Company;

import java.time.LocalDateTime;

public record CompanyResource(
        Long id,
        String name,
        String slug,
        String taxId,
        String email,
        String phone,
        String address,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static CompanyResource from(Company company) {
        return new CompanyResource(
                company.getId(),
                company.getName(),
                company.getSlug(),
                company.getTaxId(),
                company.getEmail(),
                company.getPhone(),
                company.getAddress(),
                company.getStatus(),
                company.getCreatedAt(),
                company.getUpdatedAt()
        );
    }
}
