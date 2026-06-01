package com.streamify.video.controller;

import com.streamify.video.dto.*;
import com.streamify.video.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequestDto request, HttpServletResponse response) {
        if (request.getEmail() == null || request.getPassword() == null || request.getFullName() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "All fields are required"));
        }
        if (request.getPassword().length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("message", "Password must be at least 6 characters"));
        }
        
        try {
            AuthResponseDto res = authService.signup(request, response);
            return ResponseEntity.status(HttpStatus.CREATED).body(res);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto request, HttpServletResponse response) {
        if (request.getEmail() == null || request.getPassword() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "All fields are required"));
        }

        try {
            AuthResponseDto res = authService.login(request, response);
            return ResponseEntity.ok(res);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        authService.logout(response);
        return ResponseEntity.ok(Map.of("success", true, "message", "Logout successful"));
    }

    @PostMapping("/onboarding")
    public ResponseEntity<?> onboard(@RequestBody OnboardRequestDto request, Authentication authentication) {
        List<String> missingFields = new ArrayList<>();
        if (request.getFullName() == null) missingFields.add("fullName");
        if (request.getBio() == null) missingFields.add("bio");
        if (request.getNativeLanguage() == null) missingFields.add("nativeLanguage");
        if (request.getLearningLanguage() == null) missingFields.add("learningLanguage");
        if (request.getLocation() == null) missingFields.add("location");
        if (request.getProfilePic() == null) missingFields.add("profilePic");

        if (!missingFields.isEmpty()) {
            return ResponseEntity.badRequest().body(ErrorResponseDto.builder()
                    .message("All fields are required")
                    .missingFields(missingFields)
                    .build());
        }

        String userId = authentication.getName();
        AuthResponseDto res = authService.onboard(userId, request);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe(Authentication authentication) {
        String userId = authentication.getName();
        return ResponseEntity.ok(authService.getMe(userId));
    }
}
