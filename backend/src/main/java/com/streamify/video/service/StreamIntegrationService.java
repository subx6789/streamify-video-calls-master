package com.streamify.video.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StreamIntegrationService {

    @Value("${stream.api.key}")
    private String apiKey;

    @Value("${stream.api.secret}")
    private String apiSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    public void upsertStreamUser(String id, String name, String image) {
        if (apiKey == null || apiKey.isEmpty() || apiSecret == null || apiSecret.isEmpty()) {
            System.err.println("Stream API credentials not configured");
            return;
        }

        try {
            // Server-side auth token (JWT without user_id, but with server=true)
            String serverToken = Jwts.builder()
                    .claim("server", true)
                    .signWith(getSignInKey(), Jwts.SIG.HS256)
                    .compact();

            String url = "https://chat.stream-io-api.com/users?api_key=" + apiKey;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", serverToken);
            headers.set("Stream-Auth-Type", "jwt");

            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", id);
            userMap.put("name", name);
            userMap.put("image", image);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("users", Map.of(id, userMap));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            restTemplate.postForEntity(url, request, String.class);
            System.out.println("Stream user updated for " + name);
        } catch (Exception e) {
            System.err.println("Error upserting Stream user: " + e.getMessage());
        }
    }

    public String generateStreamToken(String userId) {
        if (apiSecret == null || apiSecret.isEmpty()) {
            return null;
        }
        try {
            return Jwts.builder()
                    .claim("user_id", userId)
                    .issuedAt(new Date(System.currentTimeMillis()))
                    .signWith(getSignInKey(), Jwts.SIG.HS256)
                    .compact();
        } catch (Exception e) {
            System.err.println("Error generating Stream token: " + e.getMessage());
            return null;
        }
    }

    private SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(apiSecret.getBytes(StandardCharsets.UTF_8));
    }
}
