package com.tablelink.backoffice.onboarding.infrastructure.client.openai;

import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationAiReviewPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OpenAiSellerApplicationReviewAdapter
        implements SellerApplicationAiReviewPort {

    private final OpenAiReviewClient openAiReviewClient;

    @Override
    public SellerApplicationAiReview review(
            SellerApplicationDetail application
    ) {
        AiReviewResult result = openAiReviewClient.review(application);

        return new SellerApplicationAiReview(
                application.id(),
                result.summary(),
                result.approvalReasons(),
                result.rejectionReasons()
        );
    }
}