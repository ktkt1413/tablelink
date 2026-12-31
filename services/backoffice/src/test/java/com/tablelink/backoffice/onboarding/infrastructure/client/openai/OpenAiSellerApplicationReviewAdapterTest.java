package com.tablelink.backoffice.onboarding.infrastructure.client.openai;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OpenAiSellerApplicationReviewAdapterTest {

    // 검증 대상 — 조회한 신청서를 그대로 전달하고 신청서 ID와 AI 응답을 결합한다.
    @Test
    void mapsClientResultWithoutChoosingReasons() {
        // Given — AI가 승인 사유와 거절 사유를 함께 반환한다.
        OpenAiReviewClient client = mock(OpenAiReviewClient.class);
        var adapter = new OpenAiSellerApplicationReviewAdapter(client);
        var application = new SellerApplicationDetail(
                42L, 10L, 1234567890L, "테스트 식당", "대표자",
                "서울", "02-123-4567", "owner@example.com", "PENDING", null, null
        );
        var response = new AiReviewResult("요약", List.of("정보 확인"), List.of("보완 필요"));
        when(client.review(application)).thenReturn(response);

        // When — 어댑터에 검토를 요청한다.
        SellerApplicationAiReview actual = adapter.review(application);

        // Then — 두 사유를 그대로 유지하고 판매자 ID가 아닌 신청서 ID를 사용한다.
        verify(client).review(application);
        assertEquals(new SellerApplicationAiReview(
                42L, "요약", List.of("정보 확인"), List.of("보완 필요")
        ), actual);
    }
}
