package com.fiberdesk.api.dto;

public record UserCompanyResource(
        Long companyId,
        Long userId,
        RoleResource role,
        Boolean active
) {
}
