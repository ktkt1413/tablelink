package com.tablelink.backoffice.onboarding.presentation.dtos;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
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

    public static OnboardingAiReviewResponseDto from(
            SellerApplicationAiReview review
    ) {
        return OnboardingAiReviewResponseDto.builder()
                .applicationId(review.applicationId())
                .summary(review.summary())
                .approvalReasons(review.approvalReasons())
                .rejectionReasons(review.rejectionReasons())
                .build();
    }
}