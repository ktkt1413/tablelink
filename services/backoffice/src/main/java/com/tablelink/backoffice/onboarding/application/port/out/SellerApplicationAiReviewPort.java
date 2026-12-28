package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;

import java.util.Optional;

public interface SellerApplicationAiReviewPort {

    Optional<SellerApplicationAiReview> reviewActiveApplication(Long applicationId);
}