package com.tablelink.backoffice.onboarding.application.port.in;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;

public interface ReviewSellerApplicationUseCase {

    SellerApplicationAiReview reviewApplication(Long applicationId);
}