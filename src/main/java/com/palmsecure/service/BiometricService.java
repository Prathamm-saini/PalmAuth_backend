package com.palmsecure.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.palmsecure.dto.*;
import com.palmsecure.entity.EnrolledUserEntity;
import com.palmsecure.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class BiometricService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NeuralEngineClient neuralEngineClient;

    public EnrollResponse enroll(EnrollRequest req) {
        long startMs = System.currentTimeMillis();

        if (req.getUserId() == null || req.getUserId().isBlank())
            throw new IllegalArgumentException("userId is required");
        if (userRepository.existsById(req.getUserId()))
            throw new IllegalArgumentException("User ID '" + req.getUserId() + "' is already taken. Please choose another one.");
        if (req.getToken() == null || req.getToken().isBlank())
            throw new IllegalArgumentException("token is required");
        if (req.getCaptured() == null || req.getCaptured().isEmpty())
            throw new IllegalArgumentException("At least one spectrum capture is required");

        String spectralFingerprint = buildSpectralFingerprint(req.getCaptured());
        String bioHash = sha256(req.getUserId() + ":" + req.getToken() + ":" + spectralFingerprint);

        Map<String, List<Double>> enrolledFeatures = new HashMap<>();
        for (Map.Entry<String, String> entry : req.getCaptured().entrySet()) {
            Map<String, Object> result = neuralEngineClient.extractFeatures(entry.getValue());
            @SuppressWarnings("unchecked")
            List<Double> features = (List<Double>) result.get("features");
            enrolledFeatures.put(entry.getKey(), features);
        }

        try {
            String featuresJson = objectMapper.writeValueAsString(enrolledFeatures);
            EnrolledUserEntity entity = new EnrolledUserEntity(req.getUserId(), bioHash, featuresJson);
            userRepository.save(entity);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize enrolled features", e);
        }

        long latencyMs = System.currentTimeMillis() - startMs;
        return new EnrollResponse(req.getUserId(), latencyMs, "Enrollment successful. Persisted to MySQL.");
    }

    public VerifyResponse verify(VerifyRequest req) {
        long startMs = System.currentTimeMillis();

        if (req.getCaptured() == null || req.getCaptured().isEmpty())
            throw new IllegalArgumentException("Captured frames are required");

        String fusionRule = req.getFusionRule() != null ? req.getFusionRule() : "WHT";
        Map<String, Double> spectrumScores = new LinkedHashMap<>();

        String matchedIdentity = null;
        double bestFusedScore = 0.0;

        List<EnrolledUserEntity> allEnrolled = userRepository.findAll();

        for (EnrolledUserEntity entity : allEnrolled) {
            try {
                Map<String, List<Double>> enrolledFeatures = objectMapper.readValue(
                        entity.getFeaturesJson(), 
                        new TypeReference<Map<String, List<Double>>>() {}
                );

                Map<String, Double> scores = computeSpectrumScores(req.getCaptured(), enrolledFeatures);
                double fused = fuseScores(scores, fusionRule);
                if (fused > bestFusedScore) {
                    bestFusedScore = fused;
                    matchedIdentity = entity.getUserId();
                    spectrumScores = scores;
                }
            } catch (JsonProcessingException e) {
                // Skip invalid JSON entries
                continue;
            }
        }

        if (allEnrolled.isEmpty()) {
            spectrumScores = demoScores(req.getCaptured());
            bestFusedScore = fuseScores(spectrumScores, fusionRule);
            matchedIdentity = "demo_user";
        }

        boolean granted = bestFusedScore >= 0.72;
        String secretKey = granted ? generateSessionKey(matchedIdentity, bestFusedScore) : null;
        long latencyMs = System.currentTimeMillis() - startMs;

        return new VerifyResponse(granted, matchedIdentity, bestFusedScore, secretKey, latencyMs, spectrumScores);
    }

    public LivenessResponse checkLiveness(LivenessRequest req) {
        int frameCount = req.getFrames() != null ? req.getFrames().size() : 0;
        if (frameCount < 5) {
            return new LivenessResponse(false, 0.0, 0.0, frameCount, "insufficient_frames");
        }

        List<Map<String, Object>> frameMaps = req.getFrames().stream()
            .map(f -> Map.<String, Object>of(
                "landmarks", f.getLandmarks(), 
                "timestamp_ms", f.getTimestamp_ms()
            ))
            .toList();

        Map<String, Object> resp = neuralEngineClient.checkLiveness(frameMaps, req.isRequireGesture());
        
        boolean isLive = (Boolean) resp.get("is_live");
        double motionScore = ((Number) resp.get("motion_score")).doubleValue();
        double gestureScore = ((Number) resp.get("gesture_score")).doubleValue();
        String reason = (String) resp.get("reason");

        return new LivenessResponse(isLive, motionScore, gestureScore, frameCount, reason);
    }

    private Map<String, Double> computeSpectrumScores(Map<String, String> captured, Map<String, List<Double>> enrolledFeatures) {
        Map<String, Double> scores = new LinkedHashMap<>();
        for (String band : captured.keySet()) {
            if (!enrolledFeatures.containsKey(band)) continue;
            
            Map<String, Object> result = neuralEngineClient.extractFeatures(captured.get(band));
            @SuppressWarnings("unchecked")
            List<Double> candFeatures = (List<Double>) result.get("features");
            List<Double> enrFeatures = enrolledFeatures.get(band);
            
            double dot = 0.0, normA = 0.0, normB = 0.0;
            for(int i = 0; i < candFeatures.size(); i++) {
                dot += candFeatures.get(i) * enrFeatures.get(i);
                normA += candFeatures.get(i) * candFeatures.get(i);
                normB += enrFeatures.get(i) * enrFeatures.get(i);
            }
            double score = dot / (Math.sqrt(normA) * Math.sqrt(normB));
            scores.put(band, Math.max(0.0, Math.min(score, 0.98)));
        }
        return scores;
    }

    private Map<String, Double> demoScores(Map<String, String> captured) {
        Map<String, Double> scores = new LinkedHashMap<>();
        Random rng = new Random(42);
        for (String band : captured.keySet()) {
            scores.put(band, 0.75 + rng.nextDouble() * 0.18);
        }
        return scores;
    }

    private double fuseScores(Map<String, Double> scores, String rule) {
        if (scores.isEmpty()) return 0.0;
        List<Double> vals = new ArrayList<>(scores.values());
        return switch (rule) {
            case "SUM" -> vals.stream().mapToDouble(v -> v).average().orElse(0);
            case "MUL" -> vals.stream().reduce(1.0, (a, b) -> a * b);
            default -> {
                double total = 0, weight = 0;
                for (int i = 0; i < vals.size(); i++) {
                    double w = i + 1.0;
                    total += vals.get(i) * w;
                    weight += w;
                }
                yield total / weight;
            }
        };
    }

    private String buildSpectralFingerprint(Map<String, String> captured) {
        StringBuilder sb = new StringBuilder();
        new TreeMap<>(captured).forEach((k, v) -> sb.append(k).append(":").append(v.length()));
        return sb.toString();
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private String generateSessionKey(String identity, double score) {
        return sha256(identity + ":" + score + ":" + System.currentTimeMillis()).substring(0, 32);
    }

    public boolean checkIfUserExists(String userId) {
        return userRepository.existsById(userId);
    }

    public List<Map<String, Object>> getAllUsers() {
        return userRepository.findAll().stream().map(u -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("userId", u.getUserId());
            m.put("bioHash", u.getBioHash());
            m.put("featureBytes", u.getFeaturesJson() != null ? u.getFeaturesJson().length() : 0);
            return m;
        }).toList();
    }

    public void deleteUser(String userId) {
        if (!userRepository.existsById(userId))
            throw new IllegalArgumentException("User '" + userId + "' not found.");
        userRepository.deleteById(userId);
    }
}
