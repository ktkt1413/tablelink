package com.tablelink.backoffice.common.presentation.exception;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler =
            new ApiExceptionHandler();

    // 검증 대상 — 기존 오류 6종의 HTTP 상태와 응답 본문을 유지한다.
    @ParameterizedTest
    @CsvSource({
            "APPLICATION_NOT_FOUND, 404",
            "INVALID_APPLICATION_STATUS, 400",
            "INVALID_INPUT, 400",
            "ACCESS_DENIED, 403",
            "EXTERNAL_SERVICE_FAILURE, 500",
            "AI_REVIEW_FAILED, 503"
    })
    void preservesErrorResponse(
            ErrorCode code,
            int expectedStatus
    ) {
        // Given — 기본 메시지를 사용하는 예외와 요청을 준비한다.
        var exception = new BusinessException(code);

        var request = new MockHttpServletRequest(
                "GET",
                "/applications/42"
        );

        // When — 예외를 HTTP 응답으로 변환한다.
        var response = handler.handleBusiness(
                exception,
                request
        );

        // Then — HTTP 상태 코드를 검증한다.
        assertEquals(
                expectedStatus,
                response.getStatusCode().value()
        );

        // 응답 본문을 검증한다.
        var body = response.getBody();

        assertNotNull(body);
        assertEquals(expectedStatus, body.getStatus());
        assertEquals(code.name(), body.getTitle());
        assertEquals(code.getMessage(), body.getDetail());

        // 추가 오류 정보와 요청 경로를 검증한다.
        var properties = body.getProperties();

        assertNotNull(properties);
        assertEquals(code.name(), properties.get("code"));
        assertEquals("/applications/42", properties.get("path"));
    }

    // 검증 대상 — 직접 지정한 예외 메시지가 유지된다.
    @Test
    void preservesCustomMessage() {
        // Given — 판매자 ID가 누락된 상황을 준비한다.
        String message = "해당 신청서의 판매자 아이디가 필요합니다.";

        var exception = new BusinessException(
                ErrorCode.INVALID_INPUT,
                message
        );

        var request = new MockHttpServletRequest(
                "GET",
                "/applications/42"
        );

        // When — 예외를 HTTP 응답으로 변환한다.
        var response = handler.handleBusiness(
                exception,
                request
        );

        // Then — 직접 지정한 메시지가 응답에 남는다.
        var body = response.getBody();

        assertNotNull(body);
        assertEquals(message, body.getDetail());
    }
}