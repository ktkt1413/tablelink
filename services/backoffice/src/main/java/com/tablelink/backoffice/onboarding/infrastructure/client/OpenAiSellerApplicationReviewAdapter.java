package com.tablelink.backoffice.onboarding.infrastructure.client;

import com.tablelink.backoffice.client.OpenAiReviewClient;
import com.tablelink.backoffice.client.dtos.AiReviewResult;
import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationAiReviewPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OpenAiSellerApplicationReviewAdapter implements SellerApplicationAiReviewPort {

    private final SellerApplicationRepository repository;
    private final OpenAiReviewClient openAiReviewClient;

    @Override
    public Optional<SellerApplicationAiReview> reviewActiveApplication(Long applicationId) {
        return repository.findByIdAndDeletedAtIsNull(applicationId)
                .map(application -> {
                    AiReviewResult result = openAiReviewClient.review(application);

                    return new SellerApplicationAiReview(
                            application.getId(),
                            result.summary(),
                            result.approvalReasons(),
                            result.rejectionReasons()
                    );
                });
    }
}