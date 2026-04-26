package com.palmsecure.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NeuralEngineClient {

    private final RestTemplate restTemplate;
    // Hardcoded for demo if properties aren't set
    private final String baseUrl = "http://localhost:8000";

    public NeuralEngineClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> extractFeatures(String imageBase64) {
        Map<String, String> body = Map.of("image_b64", imageBase64);
        HttpEntity<Map<String, String>> entity = jsonEntity(body);
        ResponseEntity<Map> response =
                restTemplate.postForEntity(baseUrl + "/extract", entity, Map.class);
        if (response.getBody() == null) {
            throw new RuntimeException("Neural Engine returned an empty response from /extract");
        }
        return response.getBody();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> checkLiveness(List<Map<String, Object>> frames,
                                              boolean requireGesture) {
        Map<String, Object> body = new HashMap<>();
        body.put("frames", frames);
        body.put("require_gesture", requireGesture);
        HttpEntity<Map<String, Object>> entity = jsonEntity(body);
        ResponseEntity<Map> response =
                restTemplate.postForEntity(baseUrl + "/liveness", entity, Map.class);
        if (response.getBody() == null) {
            throw new RuntimeException("Neural Engine returned an empty response from /liveness");
        }
        return response.getBody();
    }

    private <T> HttpEntity<T> jsonEntity(T body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }
}
