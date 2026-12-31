package com.tablelink.backoffice.onboarding.application.command;

import com.tablelink.backoffice.onboarding.application.access.SellerAccess;

public record CreateSellerApplicationCommand(
        SellerAccess access,
        Long sellerId,
        Long registrationNumber,
        String businessName,
        String owner,
        String address,
        String contactNumber,
        String email
) {
}