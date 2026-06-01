package com.streamify.video.repository;

import com.streamify.video.model.FriendRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendRequestRepository extends JpaRepository<FriendRequest, String> {
    
    Optional<FriendRequest> findBySenderIdAndRecipientId(String senderId, String recipientId);
    
    List<FriendRequest> findByRecipientIdAndStatus(String recipientId, FriendRequest.RequestStatus status);
    
    List<FriendRequest> findBySenderIdAndStatus(String senderId, FriendRequest.RequestStatus status);
}
