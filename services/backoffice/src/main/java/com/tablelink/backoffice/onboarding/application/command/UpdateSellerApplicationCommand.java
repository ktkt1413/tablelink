package com.tablelink.backoffice.onboarding.application.command;

public record UpdateSellerApplicationCommand(
        Long id,
        Long registrationNumber,
        String businessName,
        String owner,
        String address,
        String contactNumber,
        String email
) {
}
