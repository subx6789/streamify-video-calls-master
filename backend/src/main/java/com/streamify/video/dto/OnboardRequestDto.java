package com.streamify.video.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OnboardRequestDto {
    private String fullName;
    private String bio;
    private String nativeLanguage;
    private String learningLanguage;
    private String location;
    private String profilePic;
}
