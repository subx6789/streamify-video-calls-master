package com.streamify.video.repository;

import com.streamify.video.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
    
    // Custom query to find users excluding the current user and their friends
    List<User> findByIdNotAndIsOnboardedTrueAndIdNotIn(String currentUserId, List<String> excludedIds);
    List<User> findByIdNotAndIsOnboardedTrue(String currentUserId);
}
