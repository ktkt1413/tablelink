package com.tablelink.backoffice.onboarding.domain.model;

public enum SellerApplicationStatus {

    PENDING("대기"),
    APPROVING("승인 처리 중"),
    APPROVED("승인"),
    APPROVAL_FAILED("승인 처리 실패"),
    APPROVAL_REQUESTED("승인 신청됨"),
    REJECTED("신청서 거절");

    private final String description;

    SellerApplicationStatus(String description) {
        this.description = description;
    }

    public static SellerApplicationStatus initial() {
        return PENDING;
    }

    public String getDescription() {
        return description;
    }
}