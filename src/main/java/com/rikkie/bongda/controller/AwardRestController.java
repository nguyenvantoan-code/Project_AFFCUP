package com.rikkie.bongda.controller;

import com.rikkie.bongda.entity.Award;
import com.rikkie.bongda.repository.AwardRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * REST API Controller for Awards
 * Handles JSON responses for frontend AJAX calls
 */
@RestController
@RequestMapping("/api")
@Slf4j
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AwardRestController {

    @Autowired
    private AwardRepository awardRepository;

    /**
     * Get awards for a specific tournament
     *
     * @param tournamentId - Tournament ID (from URL path)
     * @return ResponseEntity with List<Award> or error message
     *
     * Usage Examples:
     * - GET /api/tournaments/1/awards
     * - GET /api/tournaments/2/awards
     *
     * Success Response (200 OK):
     * [
     *   {
     *     "id": 1,
     *     "awardType": "GOLDEN_BOOT",
     *     "description": "Top Scorer - 5 goals",
     *     "player": { "id": 10, "name": "Nguyễn Văn A" },
     *     "value": 5
     *   }
     * ]
     *
     * Error Response (400 Bad Request):
     * { "error": "Invalid tournament ID", "status": 400 }
     *
     * Error Response (500 Internal Server Error):
     * { "error": "Server error occurred", "status": 500 }
     */
    @GetMapping("/tournaments/{tournamentId}/awards")
    public ResponseEntity<?> getTournamentAwards(@PathVariable Long tournamentId) {
        try {
            // Validate tournament ID
            if (tournamentId == null || tournamentId <= 0) {
                log.warn("Invalid tournament ID received: {}", tournamentId);
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                                "error", "Invalid tournament ID",
                                "tournamentId", tournamentId,
                                "status", HttpStatus.BAD_REQUEST.value()
                        ));
            }

            log.info("Fetching awards for tournament ID: {}", tournamentId);

            // Fetch awards from database
            List<Award> awards = awardRepository.findByTournamentId(tournamentId);

            // Handle null result
            if (awards == null) {
                awards = Collections.emptyList();
                log.info("Awards list was null, using empty list for tournament ID: {}", tournamentId);
            }

            log.info("Successfully fetched {} awards for tournament ID: {}", awards.size(), tournamentId);

            // Return success response
            return ResponseEntity.ok(awards);

        } catch (IllegalArgumentException e) {
            log.error("Illegal argument when fetching awards for tournament ID: {}", tournamentId, e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", "Invalid request parameter",
                            "message", e.getMessage(),
                            "status", HttpStatus.BAD_REQUEST.value()
                    ));
        } catch (Exception e) {
            log.error("Unexpected error fetching awards for tournament ID: {}", tournamentId, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Server error occurred",
                            "message", e.getMessage(),
                            "status", HttpStatus.INTERNAL_SERVER_ERROR.value()
                    ));
        }
    }

    /**
     * Alternative endpoint using RequestParam
     * Usage: GET /api/awards?tournamentId=123
     */
    @GetMapping("/awards")
    @CrossOrigin(origins = "*")
    public ResponseEntity<?> getAwardsByTournAmount(@RequestParam("tournamentId") Long tournamentId) {
        log.info("========== Processing RequestParam Awards ==========");
        log.info("Received request for tournamentId: {}", tournamentId);

        try {
            // Kiểm tra tính hợp lệ của tham số đầu vào
            if (tournamentId == null || tournamentId <= 0) {
                log.warn("Validation failed: tournamentId is null or zero/negative");
                return ResponseEntity
                        .badRequest()
                        .body(Map.of("error", "Tournament ID không hợp lệ", "status", 400));
            }

            // Gọi Repository lấy danh sách giải thưởng
            List<Award> awards = awardRepository.findByTournamentId(tournamentId);

            if (awards == null) {
                log.info("Awards list was null, using empty list");
                awards = Collections.emptyList();
            }

            log.info("Successfully found {} awards for tournamentId: {}", awards.size(), tournamentId);
            return ResponseEntity.ok(awards);

        } catch (Exception e) {
            log.error("Serious error in getAwardsByTournAmount endpoint: ", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Lỗi xử lý hệ thống nội bộ", "message", e.getMessage()));
        }
    }
}

