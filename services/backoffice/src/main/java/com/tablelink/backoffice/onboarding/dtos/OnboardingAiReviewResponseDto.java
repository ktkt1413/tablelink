package com.tablelink.backoffice.onboarding.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnboardingAiReviewResponseDto {

    private Long applicationId;
    private String summary;
    private List<String> approvalReasons;
    private List<String> rejectionReasons;
}
