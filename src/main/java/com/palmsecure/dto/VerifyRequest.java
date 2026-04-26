package com.palmsecure.dto;

import java.util.Map;

public class VerifyRequest {
    private Map<String, String> captured;  // { "850nm": "data:image/jpeg;base64,..." }
    private String fusionRule;             // "WHT" | "SUM" | "MUL"

    public Map<String, String> getCaptured() { return captured; }
    public void setCaptured(Map<String, String> captured) { this.captured = captured; }

    public String getFusionRule() { return fusionRule; }
    public void setFusionRule(String fusionRule) { this.fusionRule = fusionRule; }
}
