package com.streamify.video.dto;

import com.streamify.video.model.FriendRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FriendRequestsResponseDto {
    private List<FriendRequest> incomingReqs;
    private List<FriendRequest> acceptedReqs;
}
