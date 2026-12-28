package com.tablelink.backoffice.onboarding.application.command;


public record CreateSellerApplicationCommand(
        Long userId,
        Long sellerId,
        Long registrationNumber,
        String businessName,
        String owner,
        String address,
        String contactNumber,
        String email
) {
}