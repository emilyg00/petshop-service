package com.example.petshopservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.Map;

@Service
public class AuthServiceClient {

    @Value("${auth.service.url}")
    private String authServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public boolean isAuthenticated(String sessionId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Session-Id", sessionId);
            HttpEntity<?> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    authServiceUrl + "/auth/validate",
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }

    public String getRole(String sessionId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Session-Id", sessionId);
            HttpEntity<?> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    authServiceUrl + "/auth/validate",
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            return (String) response.getBody().get("role");
        } catch (Exception e) {
            return null;
        }
    }

    // ← aggiungi qui
    public Long getUserId(String sessionId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Session-Id", sessionId);
            HttpEntity<?> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    authServiceUrl + "/auth/validate",
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            return Long.valueOf(response.getBody().get("userId").toString());
        } catch (Exception e) {
            return null;
        }
    }
}