package com.streamify.video.controller;

import com.streamify.video.service.StreamIntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final StreamIntegrationService streamIntegrationService;

    @GetMapping("/token")
    public ResponseEntity<?> getStreamToken(Authentication authentication) {
        String userId = authentication.getName();
        String token = streamIntegrationService.generateStreamToken(userId);
        
        if (token != null) {
            return ResponseEntity.ok(Map.of("token", token));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error generating stream token"));
        }
    }
}
