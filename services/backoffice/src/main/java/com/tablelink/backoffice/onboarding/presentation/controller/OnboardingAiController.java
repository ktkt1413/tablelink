package com.tablelink.backoffice.onboarding.presentation.controller;

import com.tablelink.backoffice.common.security.Action;
import com.tablelink.backoffice.onboarding.application.port.in.ReviewSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import com.tablelink.backoffice.onboarding.presentation.dtos.OnboardingAiReviewResponseDto;
import com.tablelink.backoffice.user.annotation.Authorize;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping({
        "/backoffice/applications",
        "/backOffice/application"
})
@Tag(name = "Application AI Review", description = "입점 신청서 AI 검토 API")
@SecurityRequirements({
        @SecurityRequirement(name = "X-User-Id"),
        @SecurityRequirement(name = "X-User-Role")
})
public class OnboardingAiController {

    private final ReviewSellerApplicationUseCase reviewSellerApplicationUseCase;

    @Operation(
            summary = "입점 신청서 AI 검토",
            description = "입점 신청서 내용을 AI로 검토하고 결과를 반환합니다."
    )
    @Authorize(action = Action.READ, resourceId = "applicationId")
    @PostMapping("/{applicationId}/ai-review")
    public ResponseEntity<OnboardingAiReviewResponseDto> reviewApplication(
            @PathVariable("applicationId") Long applicationId
    ) {
        SellerApplicationAiReview review =
                reviewSellerApplicationUseCase.reviewApplication(applicationId);

        return ResponseEntity.ok(
                OnboardingAiReviewResponseDto.from(review)
        );
    }
}