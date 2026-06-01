package com.streamify.video.controller;

import com.streamify.video.dto.FriendRequestsResponseDto;
import com.streamify.video.model.FriendRequest;
import com.streamify.video.model.User;
import com.streamify.video.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<?> getRecommendedUsers(Authentication authentication) {
        String userId = authentication.getName();
        List<User> recommendedUsers = userService.getRecommendedUsers(userId);
        return ResponseEntity.ok(recommendedUsers);
    }

    @GetMapping("/friends")
    public ResponseEntity<?> getMyFriends(Authentication authentication) {
        String userId = authentication.getName();
        List<User> friends = userService.getMyFriends(userId);
        return ResponseEntity.ok(friends);
    }

    @PostMapping("/friend-request/{id}")
    public ResponseEntity<?> sendFriendRequest(@PathVariable("id") String recipientId, Authentication authentication) {
        String currentUserId = authentication.getName();
        try {
            FriendRequest request = userService.sendFriendRequest(currentUserId, recipientId);
            return ResponseEntity.status(HttpStatus.CREATED).body(request);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/friend-request/{id}/accept")
    public ResponseEntity<?> acceptFriendRequest(@PathVariable("id") String requestId, Authentication authentication) {
        String currentUserId = authentication.getName();
        try {
            userService.acceptFriendRequest(currentUserId, requestId);
            return ResponseEntity.ok(Map.of("message", "Friend request accepted"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/friend-requests")
    public ResponseEntity<?> getFriendRequests(Authentication authentication) {
        String currentUserId = authentication.getName();
        FriendRequestsResponseDto response = userService.getFriendRequests(currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/outgoing-friend-requests")
    public ResponseEntity<?> getOutgoingFriendReqs(Authentication authentication) {
        String currentUserId = authentication.getName();
        List<FriendRequest> requests = userService.getOutgoingFriendReqs(currentUserId);
        return ResponseEntity.ok(requests);
    }
}
