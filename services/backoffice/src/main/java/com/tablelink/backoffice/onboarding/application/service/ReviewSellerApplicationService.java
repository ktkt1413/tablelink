package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.in.ReviewSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationAiReviewPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewSellerApplicationService implements ReviewSellerApplicationUseCase {

    private final SellerApplicationAiReviewPort reviewPort;

    @Override
    @Transactional(readOnly = true)
    public SellerApplicationAiReview reviewApplication(Long applicationId) {
        SellerApplicationAiReview review = reviewPort.reviewActiveApplication(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));

        return selectSingleDirection(review);
    }

    private SellerApplicationAiReview selectSingleDirection(SellerApplicationAiReview review) {
        if (hasAnyReason(review.rejectionReasons())) {
            return new SellerApplicationAiReview(
                    review.applicationId(), review.summary(), List.of(), review.rejectionReasons()
            );
        }

        if (hasAnyReason(review.approvalReasons())) {
            return new SellerApplicationAiReview(
                    review.applicationId(), review.summary(), review.approvalReasons(), List.of()
            );
        }

        return new SellerApplicationAiReview(
                review.applicationId(), review.summary(), List.of(), List.of()
        );
    }

    private boolean hasAnyReason(List<String> reasons) {
        return reasons != null
                && reasons.stream().anyMatch(reason -> reason != null && !reason.isBlank());
    }
}