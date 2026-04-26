package com.palmsecure.dto;

import java.util.Map;

public class EnrollRequest {
    private String userId;
    private Map<String, String> captured;  // { "850nm": "data:image/jpeg;base64,..." }
    private String token;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Map<String, String> getCaptured() { return captured; }
    public void setCaptured(Map<String, String> captured) { this.captured = captured; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
