package com.fiberdesk.api.dto;

import java.util.List;

public record DashboardClientsResource(
        List<ClientResource> clients,
        ClientStatisticsResource statistics
) {}
