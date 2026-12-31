package com.tablelink.backoffice.onboarding.application.query;

public record PageQuery(
        int page,
        int size
) {
    public PageQuery {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "페이지 번호는 0 이상이어야 합니다."
            );
        }

        if (size < 1) {
            throw new IllegalArgumentException(
                    "페이지 크기는 1 이상이어야 합니다."
            );
        }
    }
}