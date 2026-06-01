package com.streamify.video.service;

import com.streamify.video.dto.FriendRequestsResponseDto;
import com.streamify.video.model.FriendRequest;
import com.streamify.video.model.User;
import com.streamify.video.repository.FriendRequestRepository;
import com.streamify.video.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final FriendRequestRepository friendRequestRepository;

    public List<User> getRecommendedUsers(String currentUserId) {
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<String> excludedIds = currentUser.getFriends().stream()
                .map(User::getId)
                .collect(Collectors.toList());
        excludedIds.add(currentUserId);

        return userRepository.findByIdNotAndIsOnboardedTrueAndIdNotIn(currentUserId, excludedIds);
    }

    public List<User> getMyFriends(String currentUserId) {
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return List.copyOf(currentUser.getFriends());
    }

    @Transactional
    public FriendRequest sendFriendRequest(String currentUserId, String recipientId) {
        if (currentUserId.equals(recipientId)) {
            throw new IllegalArgumentException("You can't send friend request to yourself");
        }

        User sender = userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new IllegalArgumentException("Recipient not found"));

        if (sender.getFriends().stream().anyMatch(f -> f.getId().equals(recipientId))) {
            throw new IllegalArgumentException("You are already friends with this user");
        }

        boolean requestExists = friendRequestRepository.findBySenderIdAndRecipientId(currentUserId, recipientId).isPresent() ||
                                friendRequestRepository.findBySenderIdAndRecipientId(recipientId, currentUserId).isPresent();

        if (requestExists) {
            throw new IllegalArgumentException("A friend request already exists between you and this user");
        }

        FriendRequest friendRequest = FriendRequest.builder()
                .sender(sender)
                .recipient(recipient)
                .status(FriendRequest.RequestStatus.pending)
                .build();

        return friendRequestRepository.save(friendRequest);
    }

    @Transactional
    public void acceptFriendRequest(String currentUserId, String requestId) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        if (!request.getRecipient().getId().equals(currentUserId)) {
            throw new IllegalArgumentException("You are not authorized to accept this request");
        }

        request.setStatus(FriendRequest.RequestStatus.accepted);
        friendRequestRepository.save(request);

        User sender = request.getSender();
        User recipient = request.getRecipient();

        sender.addFriend(recipient);
        recipient.addFriend(sender);

        userRepository.save(sender);
        userRepository.save(recipient);
    }

    public FriendRequestsResponseDto getFriendRequests(String currentUserId) {
        List<FriendRequest> incomingReqs = friendRequestRepository.findByRecipientIdAndStatus(currentUserId, FriendRequest.RequestStatus.pending);
        List<FriendRequest> acceptedReqs = friendRequestRepository.findBySenderIdAndStatus(currentUserId, FriendRequest.RequestStatus.accepted);

        return FriendRequestsResponseDto.builder()
                .incomingReqs(incomingReqs)
                .acceptedReqs(acceptedReqs)
                .build();
    }

    public List<FriendRequest> getOutgoingFriendReqs(String currentUserId) {
        return friendRequestRepository.findBySenderIdAndStatus(currentUserId, FriendRequest.RequestStatus.pending);
    }
}
