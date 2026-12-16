package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.ClientStatisticsResource;
import com.fiberdesk.api.dto.CreateClientRequest;
import com.fiberdesk.api.dto.UpdateClientRequest;
import com.fiberdesk.api.entity.Client;
import com.fiberdesk.api.exception.ResourceNotFoundException;
import com.fiberdesk.api.repository.ClientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final AuditService auditService;

    public ClientService(
            ClientRepository clientRepository,
            AuditService auditService
    ) {
        this.clientRepository = clientRepository;
        this.auditService = auditService;
    }

    public List<Client> getAllByCompany(Long companyId) {
        return clientRepository.findByCompanyIdAndDeletedAtIsNull(companyId);
    }

    public List<Client> getByStatus(Long companyId, Client.ClientStatus status) {
        return clientRepository.findByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, status
        );
    }

    public List<Client> searchByName(Long companyId, String name) {
        return clientRepository.findByCompanyIdAndNameContainingIgnoreCaseAndDeletedAtIsNull(
                companyId, name
        );
    }

    public Client getById(Long id, Long companyId) {
        return clientRepository
                .findByIdAndCompanyIdAndDeletedAtIsNull(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado."
                ));
    }

    @Transactional
    public Client create(Long companyId, CreateClientRequest request) {
        Client client = new Client();

        client.setCompanyId(companyId);
        client.setName(request.name());
        client.setEmail(request.email());
        client.setPhone(request.phone());
        client.setAddress(request.address());

        client.setPlan(
                request.plan() != null && !request.plan().isBlank()
                        ? request.plan()
                        : "FTTH 600 Mbps"
        );

        client.setStatus(Client.ClientStatus.active);
        client.setInstallationDate(request.installationDate());

        LocalDateTime now = LocalDateTime.now();
        client.setCreatedAt(now);
        client.setUpdatedAt(now);

        Client savedClient = clientRepository.save(client);

        auditService.log(
                "created",
                "clients",
                "Se ha creado el cliente " + savedClient.getName() + ".",
                "Client",
                savedClient.getId(),
                null,
                getClientValues(savedClient)
        );

        return savedClient;
    }

    @Transactional
    public Client update(Long id, Long companyId, UpdateClientRequest request) {
        Client client = getById(id, companyId);

        Map<String, Object> oldValues = getClientValues(client);

        client.setName(request.name());
        client.setEmail(request.email());
        client.setPhone(request.phone());
        client.setAddress(request.address());
        client.setPlan(request.plan());
        client.setInstallationDate(request.installationDate());

        client.setUpdatedAt(LocalDateTime.now());

        Client updatedClient = clientRepository.save(client);

        auditService.log(
                "updated",
                "clients",
                "Se ha actualizado el cliente " + updatedClient.getName() + ".",
                "Client",
                updatedClient.getId(),
                oldValues,
                getClientValues(updatedClient)
        );

        return updatedClient;
    }

    @Transactional
    public void delete(Long id, Long companyId) {
        Client client = getById(id, companyId);

        Map<String, Object> oldValues = getClientValues(client);

        LocalDateTime now = LocalDateTime.now();
        client.setDeletedAt(now);

        Client deletedClient = clientRepository.save(client);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("deletedAt", now);

        auditService.log(
                "deleted",
                "clients",
                "Se ha enviado a la papelera el cliente " + deletedClient.getName() + ".",
                "Client",
                deletedClient.getId(),
                oldValues,
                newValues
        );
    }

    public List<Client> getDeletedByCompany(Long companyId) {
        return clientRepository.findByCompanyIdAndDeletedAtIsNotNull(companyId);
    }

    @Transactional
    public Client restore(Long id, Long companyId) {
        Client client = clientRepository
                .findByIdAndCompanyIdAndDeletedAtIsNotNull(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente eliminado no encontrado."
                ));

        Map<String, Object> oldValues = new LinkedHashMap<>();
        oldValues.put("deletedAt", client.getDeletedAt());

        client.setDeletedAt(null);
        client.setUpdatedAt(LocalDateTime.now());

        Client restoredClient = clientRepository.save(client);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("deletedAt", null);

        auditService.log(
                "restored",
                "clients",
                "Se ha restaurado el cliente " + restoredClient.getName() + ".",
                "Client",
                restoredClient.getId(),
                oldValues,
                newValues
        );

        return restoredClient;
    }

    public Page<Client> getAllPaginated(Long companyId, Pageable pageable) {
        return clientRepository.findByCompanyIdAndDeletedAtIsNull(
                companyId, pageable
        );
    }

    public Page<Client> getByStatusPaginated(
            Long companyId,
            Client.ClientStatus status,
            Pageable pageable
    ) {
        return clientRepository.findByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, status, pageable
        );
    }

    public Page<Client> searchByNamePaginated(
            Long companyId,
            String name,
            Pageable pageable
    ) {
        return clientRepository.findByCompanyIdAndNameContainingIgnoreCaseAndDeletedAtIsNull(
                companyId, name, pageable
        );
    }

    public Page<Client> searchAdvanced(
            Long companyId,
            String name,
            String email,
            String phone,
            Client.ClientStatus status,
            Pageable pageable
    ) {
        return clientRepository.searchAdvanced(
                companyId,
                name != null && !name.isBlank() ? name.trim() : null,
                email != null && !email.isBlank() ? email.trim() : null,
                phone != null && !phone.isBlank() ? phone.trim() : null,
                status,
                pageable
        );
    }

    // Estadísticas de clientes
    public ClientStatisticsResource getStatistics(Long companyId) {

        long total = clientRepository.countByCompanyIdAndDeletedAtIsNull(companyId);

        long active = clientRepository.countByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, Client.ClientStatus.active
        );

        long pending = clientRepository.countByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, Client.ClientStatus.pending
        );

        long suspended = clientRepository.countByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, Client.ClientStatus.suspended
        );

        long deleted = clientRepository.countByCompanyIdAndDeletedAtIsNotNull(companyId);

        double activePercentage = total > 0
                ? Math.round((active * 10000.0) / total) / 100.0
                : 0.0;

        return new ClientStatisticsResource(
                total,
                active,
                pending,
                suspended,
                deleted,
                activePercentage
        );
    }

    // Obtener los datos del cliente para la auditoría
    private Map<String, Object> getClientValues(Client client) {
        Map<String, Object> values = new LinkedHashMap<>();

        values.put("name", client.getName());
        values.put("email", client.getEmail());
        values.put("phone", client.getPhone());
        values.put("address", client.getAddress());
        values.put("plan", client.getPlan());
        values.put("status", client.getStatus());
        values.put("installationDate", client.getInstallationDate());

        return values;
    }
}
