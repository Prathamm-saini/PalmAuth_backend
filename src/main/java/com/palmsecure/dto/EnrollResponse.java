package com.palmsecure.dto;

public class EnrollResponse {
    private String userId;
    private long latencyMs;
    private String message;

    public EnrollResponse() {}

    public EnrollResponse(String userId, long latencyMs, String message) {
        this.userId = userId;
        this.latencyMs = latencyMs;
        this.message = message;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
