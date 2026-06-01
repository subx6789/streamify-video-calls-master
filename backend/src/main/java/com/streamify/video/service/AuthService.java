package com.streamify.video.service;

import com.streamify.video.dto.AuthResponseDto;
import com.streamify.video.dto.LoginRequestDto;
import com.streamify.video.dto.OnboardRequestDto;
import com.streamify.video.dto.SignupRequestDto;
import com.streamify.video.model.User;
import com.streamify.video.repository.UserRepository;
import com.streamify.video.security.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StreamIntegrationService streamIntegrationService;

    @Transactional
    public AuthResponseDto signup(SignupRequestDto request, HttpServletResponse response) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists, please use a diffrent one");
        }

        int idx = new Random().nextInt(100) + 1;
        String randomAvatar = "https://avatar.iran.liara.run/public/" + idx + ".png";

        User user = User.builder()
                .email(request.getEmail())
                .fullName(request.getFullName())
                .password(passwordEncoder.encode(request.getPassword()))
                .profilePic(randomAvatar)
                .build();

        user = userRepository.save(user);

        streamIntegrationService.upsertStreamUser(user.getId(), user.getFullName(), user.getProfilePic());

        setJwtCookie(response, user.getId());

        return AuthResponseDto.builder()
                .success(true)
                .user(user)
                .build();
    }

    public AuthResponseDto login(LoginRequestDto request, HttpServletResponse response) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        setJwtCookie(response, user.getId());

        return AuthResponseDto.builder()
                .success(true)
                .user(user)
                .build();
    }

    public void logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwt", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }

    @Transactional
    public AuthResponseDto onboard(String userId, OnboardRequestDto request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setFullName(request.getFullName());
        user.setBio(request.getBio());
        user.setNativeLanguage(request.getNativeLanguage());
        user.setLearningLanguage(request.getLearningLanguage());
        user.setLocation(request.getLocation());
        if (request.getProfilePic() != null && !request.getProfilePic().isEmpty()) {
            user.setProfilePic(request.getProfilePic());
        }
        user.setOnboarded(true);

        user = userRepository.save(user);

        streamIntegrationService.upsertStreamUser(user.getId(), user.getFullName(), user.getProfilePic());

        return AuthResponseDto.builder()
                .success(true)
                .user(user)
                .build();
    }

    public AuthResponseDto getMe(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return AuthResponseDto.builder()
                .success(true)
                .user(user)
                .build();
    }

    private void setJwtCookie(HttpServletResponse response, String userId) {
        String token = jwtService.generateToken(userId);
        Cookie cookie = new Cookie("jwt", token);
        cookie.setMaxAge(7 * 24 * 60 * 60);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        // cookie.setSecure(true); // Uncomment in production
        response.addCookie(cookie);
    }
}
