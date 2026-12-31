package com.tablelink.backoffice.client;

import com.tablelink.backoffice.onboarding.infrastructure.client.openai.OpenAiReviewClientImpl;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenAiReviewClientImplTest {

    // 검증 대상 — API 키가 없으면 외부 요청 전에 검토 실패 예외가 발생한다.
    @Test
    void reviewThrowsAiReviewFailedWhenApiKeyIsBlank() {
        // Given — API 키를 빈 문자열로 설정한다.
        OpenAiReviewClientImpl client = new OpenAiReviewClientImpl(new ObjectMapper());
        ReflectionTestUtils.setField(client, "apiKey", "");
        ReflectionTestUtils.setField(client, "model", "gpt-5.4-mini");

        // When — 신청서 검토를 요청한다.
        assertThatThrownBy(() -> client.review(createApplication()))
                // Then — AI 검토 실패 코드가 반환된다.
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.AI_REVIEW_FAILED);
    }

    private SellerApplicationDetail createApplication() {
        return new SellerApplicationDetail(
                1L, 10L, 1234567890L, "강남 한식당", "홍길동",
                "서울 강남구", "010-1234-5678", "owner@example.com",
                "APPROVAL_REQUESTED", null, null
        );
    }
}
