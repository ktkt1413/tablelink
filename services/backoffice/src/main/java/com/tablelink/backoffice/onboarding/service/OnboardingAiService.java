package com.tablelink.backoffice.onboarding.service;

import com.tablelink.backoffice.onboarding.dtos.OnboardingAiReviewResponseDto;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import com.tablelink.backoffice.client.dtos.AiReviewResult;
import com.tablelink.backoffice.client.OpenAiReviewClient;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OnboardingAiService {

    private final SellerApplicationRepository repository;
    private final OpenAiReviewClient openAiReviewClient;

    @Transactional(readOnly = true)
    public OnboardingAiReviewResponseDto reviewApplication(Long applicationId) {
        SellerApplication sellerApplication = repository.findByIdAndDeletedAtIsNull(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));

        AiReviewResult result = openAiReviewClient.review(sellerApplication);
        AiReviewResult singleDirectionResult = selectSingleDirection(result);

        return OnboardingAiReviewResponseDto.builder()
                .applicationId(sellerApplication.getId())
                .summary(singleDirectionResult.summary())
                .approvalReasons(singleDirectionResult.approvalReasons())
                .rejectionReasons(singleDirectionResult.rejectionReasons())
                .build();
    }

    private AiReviewResult selectSingleDirection(AiReviewResult result) {
        if (hasAnyReason(result.rejectionReasons())) {
            return new AiReviewResult(result.summary(), List.of(), result.rejectionReasons());
        }
        if (hasAnyReason(result.approvalReasons())) {
            return new AiReviewResult(result.summary(), result.approvalReasons(), List.of());
        }
        return new AiReviewResult(result.summary(), List.of(), List.of());
    }

    private boolean hasAnyReason(List<String> reasons) {
        return reasons != null && reasons.stream().anyMatch(reason -> reason != null && !reason.isBlank());
    }
}
