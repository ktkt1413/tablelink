package com.tablelink.backoffice.onboarding.application.command;

import com.tablelink.backoffice.common.enums.BusinessType;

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
