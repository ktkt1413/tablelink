package com.tablelink.backoffice.onboarding.domain.model;

public record SellerApplication(
        Long id,
        SellerApplicationStatus status
) {

    public SellerApplication withStatus(SellerApplicationStatus newStatus) {
        return new SellerApplication(id, newStatus);
    }
}