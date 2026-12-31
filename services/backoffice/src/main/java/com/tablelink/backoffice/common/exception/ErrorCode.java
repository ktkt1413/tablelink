package com.tablelink.backoffice.common.exception;

public enum ErrorCode {

    APPLICATION_NOT_FOUND("찾으시는 신청서가 존재하지 않습니다."),

    INVALID_APPLICATION_STATUS("신청서 상태가 올바르지 않습니다."),

    INVALID_INPUT("입력값이 올바르지 않습니다. 다시 입력해주세요."),

    ACCESS_DENIED("접근 권한이 없습니다."),

    EXTERNAL_SERVICE_FAILURE("외부 서비스 호출 실패"),

    AI_REVIEW_FAILED("AI 신청서 검토 생성에 실패했습니다.");

    private final String message;

    ErrorCode(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}