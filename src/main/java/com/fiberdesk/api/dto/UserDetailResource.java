package com.fiberdesk.api.dto;

import java.time.LocalDateTime;

public record UserDetailResource(
        Long id,
        String name,
        String email,
        LocalDateTime createdAt,
        UserCompanyResource company
) {
}
