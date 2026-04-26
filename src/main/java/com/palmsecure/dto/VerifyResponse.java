package com.palmsecure.dto;

import java.util.Map;

public class VerifyResponse {
    private boolean granted;
    private String identity;
    private double fusedScore;
    private String secretKey;
    private long latencyMs;
    private Map<String, Double> spectrumScores;

    public VerifyResponse() {}

    public VerifyResponse(boolean granted, String identity, double fusedScore,
                          String secretKey, long latencyMs, Map<String, Double> spectrumScores) {
        this.granted = granted;
        this.identity = identity;
        this.fusedScore = fusedScore;
        this.secretKey = secretKey;
        this.latencyMs = latencyMs;
        this.spectrumScores = spectrumScores;
    }

    public boolean isGranted() { return granted; }
    public void setGranted(boolean granted) { this.granted = granted; }

    public String getIdentity() { return identity; }
    public void setIdentity(String identity) { this.identity = identity; }

    public double getFusedScore() { return fusedScore; }
    public void setFusedScore(double fusedScore) { this.fusedScore = fusedScore; }

    public String getSecretKey() { return secretKey; }
    public void setSecretKey(String secretKey) { this.secretKey = secretKey; }

    public long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }

    public Map<String, Double> getSpectrumScores() { return spectrumScores; }
    public void setSpectrumScores(Map<String, Double> spectrumScores) { this.spectrumScores = spectrumScores; }
}
