package com.tablelink.backoffice.onboarding.infrastructure.client.openai;

import java.util.List;

public record AiReviewResult(
        String summary,
        List<String> approvalReasons,
        List<String> rejectionReasons
) {
}
