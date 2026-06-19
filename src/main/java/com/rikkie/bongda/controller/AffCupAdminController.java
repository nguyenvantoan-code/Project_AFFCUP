package com.rikkie.bongda.controller;

import com.rikkie.bongda.service.AffCupDataLoader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/aff-cup-data")
@Slf4j
public class AffCupAdminController {

    @Autowired private AffCupDataLoader affCupDataLoader;

    /**
     * Endpoint to manually trigger loading AFF Cup historical data from JSON.
     * This is a one-time operation; if data already exists, it will skip.
     *
     * POST /api/admin/aff-cup-data/load
     */
    @PostMapping("/load")
    public ResponseEntity<Map<String, String>> loadAffCupData() {
        Map<String, String> response = new HashMap<>();
        log.info("Admin triggered AFF Cup data loading");

        try {
            affCupDataLoader.loadAffCupData();
            response.put("status", "success");
            response.put("message", "AFF Cup historical data loaded successfully. Check logs for details.");
            log.info("AFF Cup data loading completed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to load AFF Cup data: " + e.getMessage());
            log.error("Error loading AFF Cup data", e);
            return ResponseEntity.status(500).body(response);
        }
    }
}

