package com.rikkie.bongda.controller;

import com.rikkie.bongda.exception.ExternalApiException;
import com.rikkie.bongda.service.FootballApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/football-api")
@Slf4j
public class FootballApiController {

    @Autowired
    private FootballApiService footballApiService;

    /**
     * Endpoint để fetch upcoming matches từ external API và save vào database.
     * POST /api/admin/football-api/fetch-matches
     *
     * Response: { "message": "... " }
     */
    @PostMapping("/fetch-matches")
    public ResponseEntity<Object> fetchUpcomingMatches() {
        log.info("Received request to fetch upcoming matches from external API");
        try {
            footballApiService.fetchUpcomingMatches();
            return ResponseEntity.ok().body(java.util.Collections.singletonMap("message", "Successfully fetched and saved matches from external API"));
        } catch (Exception ex) {
            if (ex instanceof ExternalApiException e) {
                log.error("External API error fetching matches: status={}, body={}", e.getStatus(), e.getBody());
                java.util.Map<String, Object> body = new java.util.HashMap<>();
                body.put("error", "External API error");
                body.put("status", e.getStatus().value());
                body.put("details", e.getBody());
                return ResponseEntity.status(e.getStatus()).body(body);
            }

            log.error("Error fetching matches", ex);
            java.util.Map<String, Object> body = new java.util.HashMap<>();
            body.put("error", "Internal server error");
            body.put("details", ex.getMessage());
            return ResponseEntity.status(500).body(body);
        }
    }
}

