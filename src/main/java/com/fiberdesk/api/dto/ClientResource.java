package com.fiberdesk.api.dto;

import com.fiberdesk.api.entity.Client;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ClientResource(
        Long id,
        Long companyId,
        String name,
        String email,
        String phone,
        String address,
        String plan,
        Client.ClientStatus status,
        LocalDate installationDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ClientResource from(Client client) {
        return new ClientResource(
                client.getId(),
                client.getCompanyId(),
                client.getName(),
                client.getEmail(),
                client.getPhone(),
                client.getAddress(),
                client.getPlan(),
                client.getStatus(),
                client.getInstallationDate(),
                client.getCreatedAt(),
                client.getUpdatedAt()
        );
    }
}
