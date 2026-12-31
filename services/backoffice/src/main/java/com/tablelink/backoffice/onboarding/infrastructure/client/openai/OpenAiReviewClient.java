package com.tablelink.backoffice.onboarding.infrastructure.client.openai;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface OpenAiReviewClient {

    AiReviewResult review(SellerApplicationDetail application);
}