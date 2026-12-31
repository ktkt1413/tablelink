package com.tablelink.backoffice.onboarding.application.result;

import java.util.List;

public record PageResult<T>(
        List<T> content,
        long totalElements
) {
    public PageResult {
        content = List.copyOf(content);
    }
}