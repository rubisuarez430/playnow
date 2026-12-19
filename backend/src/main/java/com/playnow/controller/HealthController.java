package com.playnow.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Health check used by the hosting platform.
 */
@RestController
public class HealthController {

    /** GET /api/health - API status. */
    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "application", "PlayNow API", "time", LocalDateTime.now().toString());
    }
}
