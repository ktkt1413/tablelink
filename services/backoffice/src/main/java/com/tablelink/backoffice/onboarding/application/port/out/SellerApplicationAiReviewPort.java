package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface SellerApplicationAiReviewPort {

    SellerApplicationAiReview review(SellerApplicationDetail application);
}