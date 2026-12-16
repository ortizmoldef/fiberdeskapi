package com.fiberdesk.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @GetMapping
    public Map<String, Object> health() {
        return Map.of(
                "success", true,
                "message", "FiberDesk API funcionando correctamente.",
                "data", Map.of(
                        "status", "UP",
                        "application", "FiberDesk API"
                )
        );
    }
}
