package com.tablelink.backoffice.onboarding.application.result;

import java.util.List;

public record SellerApplicationAiReview(
        Long applicationId,
        String summary,
        List<String> approvalReasons,
        List<String> rejectionReasons
) {
}