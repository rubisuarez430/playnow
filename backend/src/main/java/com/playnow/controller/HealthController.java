package com.playnow.controller;

import com.playnow.dto.ApiResponses.StatsResponse;
import com.playnow.service.AuctionService;
import com.playnow.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Health check used by the hosting platform and public figures for the home page.
 */
@RestController
public class HealthController {

    private final JdbcTemplate jdbcTemplate;
    private final AuctionService auctionService;
    private final UserService userService;

    public HealthController(JdbcTemplate jdbcTemplate, AuctionService auctionService, UserService userService) {
        this.jdbcTemplate = jdbcTemplate;
        this.auctionService = auctionService;
        this.userService = userService;
    }

    /** GET /api/health - API and database status (503 when the database does not answer). */
    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("application", "PlayNow API");
        body.put("time", LocalDateTime.now().toString());
        boolean databaseUp;
        try {
            databaseUp = Integer.valueOf(1).equals(jdbcTemplate.queryForObject("SELECT 1", Integer.class));
        } catch (RuntimeException e) {
            databaseUp = false;
        }
        body.put("database", databaseUp ? "UP" : "DOWN");
        body.put("status", databaseUp ? "UP" : "DOWN");
        return ResponseEntity.status(databaseUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    /** GET /api/stats - active auctions, registered users and bids. */
    @GetMapping("/api/stats")
    public StatsResponse stats() {
        return new StatsResponse(auctionService.countActive(), userService.count(), auctionService.countBids());
    }
}
