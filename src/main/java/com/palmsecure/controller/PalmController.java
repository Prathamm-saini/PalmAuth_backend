package com.palmsecure.controller;

import com.palmsecure.dto.*;
import com.palmsecure.service.BiometricService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class PalmController {

    private final BiometricService biometricService;

    public PalmController(BiometricService biometricService) {
        this.biometricService = biometricService;
    }

    /**
     * POST /api/v1/enroll
     * Body: { userId, captured: { "850nm": "base64..." }, token }
     * Returns: { userId, latencyMs, message }
     */
    @PostMapping("/enroll")
    public ResponseEntity<?> enroll(@RequestBody EnrollRequest request) {
        try {
            EnrollResponse response = biometricService.enroll(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }

    /**
     * POST /api/v1/verify
     * Body: { captured: { "850nm": "base64..." }, fusionRule: "WHT" }
     * Returns: { granted, identity, fusedScore, secretKey, latencyMs, spectrumScores }
     */
    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody VerifyRequest request) {
        try {
            VerifyResponse response = biometricService.verify(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }

    /**
     * POST /api/v1/liveness
     * Body: { frames: [{ landmarks: [[x,y],...], timestamp_ms }], requireGesture }
     * Returns: { is_live, motion_score, gesture_score, frames_analyzed, reason }
     */
    @PostMapping("/liveness")
    public ResponseEntity<?> liveness(@RequestBody LivenessRequest request) {
        try {
            LivenessResponse response = biometricService.checkLiveness(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Liveness check failed: " + e.getMessage()));
        }
    }

    /**
     * GET /api/v1/check-id?userId=...
     * Returns: { available: true/false }
     */
    @GetMapping("/check-id")
    public ResponseEntity<?> checkId(@RequestParam String userId) {
        boolean exists = biometricService.checkIfUserExists(userId);
        return ResponseEntity.ok(Map.of("available", !exists));
    }

    /**
     * GET /api/v1/admin/users
     * Returns list of all enrolled users (without features_json to keep payload small)
     */
    @GetMapping("/admin/users")
    public ResponseEntity<?> adminListUsers() {
        try {
            var users = biometricService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DELETE /api/v1/admin/users/{userId}
     * Revokes (deletes) an enrolled identity from the database
     */
    @DeleteMapping("/admin/users/{userId}")
    public ResponseEntity<?> adminDeleteUser(@PathVariable String userId) {
        try {
            biometricService.deleteUser(userId);
            return ResponseEntity.ok(Map.of("message", "Identity '" + userId + "' revoked successfully."));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/v1/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "PalmSecure Auth Server"));
    }
}
