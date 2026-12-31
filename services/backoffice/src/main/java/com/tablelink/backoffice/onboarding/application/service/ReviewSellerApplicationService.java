package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.in.ReviewSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.LoadSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationAiReviewPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.domain.policy.SellerApplicationReviewPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewSellerApplicationService
        implements ReviewSellerApplicationUseCase {

    private final LoadSellerApplicationPort loadPort;
    private final SellerApplicationAiReviewPort reviewPort;

    @Override
    public SellerApplicationAiReview reviewApplication(Long applicationId) {

        SellerApplicationDetail application =
                loadPort.findActiveById(applicationId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        ErrorCode.APPLICATION_NOT_FOUND
                                )
                        );

        SellerApplicationAiReview review =
                reviewPort.review(application);

        var info = new SellerApplicationReviewPolicy.ApplicationInfo(
                application.registrationNumber(),
                application.businessName(),
                application.owner(),
                application.address(),
                application.contactNumber(),
                application.email()
        );

        var result = SellerApplicationReviewPolicy.evaluate(
                info,
                review.summary(),
                review.approvalReasons(),
                review.rejectionReasons()
        );

        return new SellerApplicationAiReview(
                application.id(),
                result.summary(),
                result.approvalReasons(),
                result.rejectionReasons()
        );
    }
}