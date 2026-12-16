package com.fiberdesk.api.controller;

import com.fiberdesk.api.dto.ClientResource;
import com.fiberdesk.api.dto.ClientStatisticsResource;
import com.fiberdesk.api.dto.CreateClientRequest;
import com.fiberdesk.api.dto.UpdateClientRequest;
import com.fiberdesk.api.dto.DashboardClientsResource;
import com.fiberdesk.api.entity.Client;
import com.fiberdesk.api.security.SecurityUtils;
import com.fiberdesk.api.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clients")
public class ClientController {

    private final ClientService clientService;
    private final SecurityUtils securityUtils;

    public ClientController(
            ClientService clientService,
            SecurityUtils securityUtils
    ) {
        this.clientService = clientService;
        this.securityUtils = securityUtils;
    }

    private Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "El número de página no puede ser negativo."
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "El tamaño de página debe estar entre 1 y 100."
            );
        }

        List<String> allowedFields = List.of(
                "id", "name", "email", "phone", "address",
                "plan", "status", "installationDate",
                "createdAt", "updatedAt"
        );

        if (sortBy == null || !allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "El campo de ordenación no está permitido."
            );
        }

        if (direction == null ||
                (!direction.equalsIgnoreCase("asc")
                        && !direction.equalsIgnoreCase("desc"))) {
            throw new IllegalArgumentException(
                    "La dirección debe ser asc o desc."
            );
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return PageRequest.of(page, size, sort);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('clients.view')")
    public List<ClientResource> getAll() {
        Long companyId = securityUtils.getCurrentCompanyId();

        return clientService.getAllByCompany(companyId)
                .stream()
                .map(ClientResource::from)
                .toList();
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('clients.view')")
    public List<ClientResource> getByStatus(
            @PathVariable Client.ClientStatus status
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        return clientService.getByStatus(companyId, status)
                .stream()
                .map(ClientResource::from)
                .toList();
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('clients.view')")
    public List<ClientResource> search(
            @RequestParam String name
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        return clientService.searchByName(companyId, name)
                .stream()
                .map(ClientResource::from)
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('clients.view')")
    public ClientResource getById(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        return ClientResource.from(
                clientService.getById(id, companyId)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('clients.create')")
    public ClientResource create(
            @Valid @RequestBody CreateClientRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        return ClientResource.from(
                clientService.create(companyId, request)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('clients.update')")
    public ClientResource update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateClientRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        return ClientResource.from(
                clientService.update(id, companyId, request)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('clients.delete')")
    public void delete(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        clientService.delete(id, companyId);
    }

    @GetMapping("/deleted")
    @PreAuthorize("hasAuthority('clients.view')")
    public List<ClientResource> getDeleted() {
        Long companyId = securityUtils.getCurrentCompanyId();

        return clientService.getDeletedByCompany(companyId)
                .stream()
                .map(ClientResource::from)
                .toList();
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasAuthority('clients.update')")
    public ClientResource restore(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        return ClientResource.from(
                clientService.restore(id, companyId)
        );
    }

    @GetMapping("/paginated")
    @PreAuthorize("hasAuthority('clients.view')")
    public Page<ClientResource> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return clientService.getAllPaginated(companyId, pageable)
                .map(ClientResource::from);
    }

    @GetMapping("/paginated/status/{status}")
    @PreAuthorize("hasAuthority('clients.view')")
    public Page<ClientResource> getByStatusPaginated(
            @PathVariable Client.ClientStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return clientService.getByStatusPaginated(
                companyId, status, pageable
        ).map(ClientResource::from);
    }

    @GetMapping("/paginated/search")
    @PreAuthorize("hasAuthority('clients.view')")
    public Page<ClientResource> searchPaginated(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return clientService.searchByNamePaginated(
                companyId, name, pageable
        ).map(ClientResource::from);
    }

    @GetMapping("/advanced")
    @PreAuthorize("hasAuthority('clients.view')")
    public Page<ClientResource> searchAdvanced(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Client.ClientStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return clientService.searchAdvanced(
                companyId, name, email, phone, status, pageable
        ).map(ClientResource::from);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('clients.view')")
    public ClientStatisticsResource getStatistics() {
        Long companyId = securityUtils.getCurrentCompanyId();

        return clientService.getStatistics(companyId);
    }


    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('clients.view')")
    public DashboardClientsResource getDashboardData() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<ClientResource> clients = clientService.getAllByCompany(companyId)
                .stream()
                .map(ClientResource::from)
                .toList();

        ClientStatisticsResource statistics = clientService.getStatistics(companyId);

        return new DashboardClientsResource(clients, statistics);
    }

}
