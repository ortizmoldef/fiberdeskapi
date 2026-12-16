package com.fiberdesk.api.dto;

import com.fiberdesk.api.entity.ActivityLog;
import java.time.LocalDateTime;

public record ActivityLogResource(
        Long id,
        Long companyId,
        Long userId,
        String action,
        String module,
        String description,
        String subjectType,
        Long subjectId,
        String oldValues,
        String newValues,
        String ipAddress,
        String userAgent,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ActivityLogResource from(ActivityLog activityLog) {
        return new ActivityLogResource(
                activityLog.getId(),
                activityLog.getCompanyId(),
                activityLog.getUserId(),
                activityLog.getAction(),
                activityLog.getModule(),
                activityLog.getDescription(),
                activityLog.getSubjectType(),
                activityLog.getSubjectId(),
                activityLog.getOldValues(),
                activityLog.getNewValues(),
                activityLog.getIpAddress(),
                activityLog.getUserAgent(),
                activityLog.getCreatedAt(),
                activityLog.getUpdatedAt()
        );
    }
}
