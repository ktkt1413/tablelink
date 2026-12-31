package com.tablelink.backoffice.onboarding.application.query;

import java.time.LocalDateTime;

public record SearchSellerApplicationsQuery(
        Long id,
        Long sellerId,
        Long registrationNumber,
        String businessName,
        String owner,
        LocalDateTime createdFrom,
        LocalDateTime createdTo
) {
    public SearchSellerApplicationsQuery withSellerId(
            Long scopedSellerId
    ) {
        return new SearchSellerApplicationsQuery(
                id,
                scopedSellerId,
                registrationNumber,
                businessName,
                owner,
                createdFrom,
                createdTo
        );
    }
}
