package com.tablelink.backoffice.onboarding.application.result;

import java.time.LocalDateTime;

public record SellerApplicationDetail (
        Long id,
        Long sellerId,
        Long registrationNumber,
        String businessName,
        String owner,
        String businessType,
        String address,
        String contactNumber,
        String email,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
