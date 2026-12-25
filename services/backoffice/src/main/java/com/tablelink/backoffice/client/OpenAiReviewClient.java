package com.tablelink.backoffice.client;

import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.client.dtos.AiReviewResult;

public interface OpenAiReviewClient {
    AiReviewResult review(SellerApplication sellerApplication);
}
