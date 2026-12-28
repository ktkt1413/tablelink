package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

import java.time.LocalDateTime;

public interface CreateSellerApplicationPort {
    SellerApplicationDetail insert(NewApplication application);

    record NewApplication(
            Long sellerId,
            Long registrationNumber,
            String businessName,
            String owner,
            String address,
            String contactNumber,
            String email,
            LocalDateTime createdAt
    ) {
    }
}