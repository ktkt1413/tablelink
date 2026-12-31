package com.tablelink.backoffice.onboarding.domain.policy;

import java.util.ArrayList;
import java.util.List;

public final class SellerApplicationReviewPolicy {

    private SellerApplicationReviewPolicy() {
    }

    public record ApplicationInfo(
            Long registrationNumber,
            String businessName,
            String owner,
            String address,
            String contactNumber,
            String email
    ) {
    }

    public record Review(
            String summary,
            List<String> approvalReasons,
            List<String> rejectionReasons
    ) {
    }

    public static Review evaluate(
            ApplicationInfo application,
            String summary,
            List<String> approvalReasons,
            List<String> rejectionReasons
    ) {
        List<String> missing =
                createFallbackRejectionReasons(application);

        String text = summary == null
                ? createFallbackSummary(application)
                : summary;

        if (!missing.isEmpty()) {
            List<String> reasons =
                    summary != null && hasAnyReason(rejectionReasons)
                            ? rejectionReasons
                            : missing;

            return new Review(
                    text,
                    List.of(),
                    normalizeReasons(reasons)
            );
        }

        List<String> reasons =
                summary != null && hasAnyReason(approvalReasons)
                        ? approvalReasons
                        : createFallbackApprovalReasons(application);

        return new Review(
                text,
                normalizeReasons(reasons),
                List.of()
        );
    }

    private static String createFallbackSummary(
            ApplicationInfo application
    ) {
        return "%s 소재의 음식점 등록 신청입니다. 사업장명은 %s이며, 입력된 신청 정보를 기준으로 관리자 검토가 필요합니다."
                .formatted(
                        valueOf(application.address()),
                        valueOf(application.businessName())
                );
    }

    private static List<String> createFallbackApprovalReasons(
            ApplicationInfo application
    ) {
        List<String> reasons = new ArrayList<>();

        if (hasText(application.businessName())) {
            reasons.add("사업장명이 입력되어 신청 대상 사업장을 확인할 수 있습니다.");
        }

        if (hasText(application.owner())) {
            reasons.add("대표자명이 입력되어 신청 주체를 검토할 수 있습니다.");
        }

        if (application.registrationNumber() != null) {
            reasons.add("사업자 등록번호가 입력되어 사업자 정보 확인을 진행할 수 있습니다.");
        }

        if (hasText(application.address())) {
            reasons.add("주소 정보가 입력되어 사업장 위치를 검토할 수 있습니다.");
        }

        if (hasText(application.contactNumber())) {
            reasons.add("연락처가 입력되어 추가 확인 또는 보완 요청이 가능합니다.");
        }

        return reasons;
    }

    private static List<String> createFallbackRejectionReasons(
            ApplicationInfo application
    ) {
        List<String> reasons = new ArrayList<>();

        if (application.registrationNumber() == null) {
            reasons.add("사업자 등록 정보 확인이 필요합니다.");
        }

        if (!hasText(application.businessName())) {
            reasons.add("사업장명 정보 확인이 필요합니다.");
        }

        if (!hasText(application.owner())) {
            reasons.add("대표자명 정보 확인이 필요합니다.");
        }

        if (!hasText(application.address())) {
            reasons.add("주소 정보 확인이 필요합니다.");
        }

        if (!hasText(application.contactNumber())) {
            reasons.add("연락처 정보 확인이 필요합니다.");
        }

        if (!hasText(application.email())) {
            reasons.add("이메일 정보 확인이 필요합니다.");
        }

        return reasons;
    }

    private static List<String> normalizeReasons(
            List<String> reasons
    ) {
        List<String> normalized = new ArrayList<>(
                reasons.stream()
                        .filter(SellerApplicationReviewPolicy::hasText)
                        .toList()
        );

        while (normalized.size() < 3) {
            normalized.add("");
        }

        return normalized.stream()
                .limit(3)
                .toList();
    }

    private static boolean hasAnyReason(List<String> reasons) {
        return reasons != null
                && reasons.stream()
                .anyMatch(SellerApplicationReviewPolicy::hasText);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String valueOf(Object value) {
        return value == null ? "미입력" : String.valueOf(value);
    }
}