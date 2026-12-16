package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.ActivityLogResource;
import com.fiberdesk.api.repository.ActivityLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    // Obtener los registros de auditoría de una empresa
    public Page<ActivityLogResource> getAllByCompany(
            Long companyId,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt").nullsLast(),
                        Sort.Order.desc("id")
                )
        );

        return activityLogRepository
                .findByCompanyId(companyId, pageable)
                .map(ActivityLogResource::from);
    }
}
