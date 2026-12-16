package com.fiberdesk.api.service;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.fiberdesk.api.entity.ActivityLog;
import com.fiberdesk.api.repository.ActivityLogRepository;
import com.fiberdesk.api.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Service
public class AuditService {

    private final ActivityLogRepository activityLogRepository;
    private final SecurityUtils securityUtils;
    private final ObjectMapper objectMapper;

    public AuditService(
            ActivityLogRepository activityLogRepository,
            SecurityUtils securityUtils,
            ObjectMapper objectMapper
    ) {
        this.activityLogRepository = activityLogRepository;
        this.securityUtils = securityUtils;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void log(
            String action,
            String module,
            String description,
            String subjectType,
            Long subjectId,
            Object oldValues,
            Object newValues
    ) {
        ActivityLog activityLog = new ActivityLog();

        activityLog.setCompanyId(securityUtils.getCurrentCompanyId());
        activityLog.setUserId(securityUtils.getCurrentUserId());
        activityLog.setAction(action);
        activityLog.setModule(module);
        activityLog.setDescription(description);
        activityLog.setSubjectType(subjectType);
        activityLog.setSubjectId(subjectId);
        activityLog.setOldValues(toJson(oldValues));
        activityLog.setNewValues(toJson(newValues));

        HttpServletRequest request = getCurrentRequest();

        if (request != null) {
            activityLog.setIpAddress(request.getRemoteAddr());
            activityLog.setUserAgent(request.getHeader("User-Agent"));
        }

        LocalDateTime now = LocalDateTime.now();

        activityLog.setCreatedAt(now);
        activityLog.setUpdatedAt(now);

        activityLogRepository.save(activityLog);
    }

    private String toJson(Object values) {
        if (values == null) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(values);
        } catch (JacksonException exception) {
            throw new IllegalStateException(
                    "No se pudieron convertir los datos de auditoría a JSON.",
                    exception
            );
        }
    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes)
                        RequestContextHolder.getRequestAttributes();

        return attributes != null
                ? attributes.getRequest()
                : null;
    }
}