package com.tablelink.backoffice.onboarding.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.infrastructure.client.openai.OpenAiReviewClientImpl;
import com.tablelink.backoffice.onboarding.infrastructure.client.openai.OpenAiSellerApplicationReviewAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AiReviewFlowTest {
    // 검증 대상 — 필수 정보가 모두 있으면 AI가 양쪽 사유를 줘도 승인 사유만 표시한다.
    @Test
    void completeApplicationUsesApprovalReasons() throws Exception {
        // Given — AI 응답에는 양쪽 사유가 있다.
        String content = """
                {"summary":"요약","approvalReasons":["확인"],"rejectionReasons":["보완"]}
                """;
        // When — 필수 정보가 모두 있는 신청서를 검토한다.
        var result = review("seller@example.com", content);
        // Then — 기존 응답의 사유 세 칸과 빈 거절 목록을 유지한다.
        assertEquals(new SellerApplicationAiReview(42L, "요약",
                List.of("확인", "", ""), List.of()), result);
    }

    // 검증 대상 — AI 응답을 파싱할 수 없으면 누락된 정보로 사유를 생성한다.
    @Test
    void malformedResponseUsesFallback() throws Exception {
        // Given — 이메일이 비어 있고 AI 응답은 잘못된 JSON이다.
        String email = " ";
        // When — 검토를 요청한다.
        var result = review(email, "{");
        // Then — 대체 요약과 이메일 확인 사유를 반환한다.
        assertTrue(result.summary().contains("테스트 식당"));
        assertEquals(List.of(), result.approvalReasons());
        assertEquals(List.of("이메일 정보 확인이 필요합니다.", "", ""), result.rejectionReasons());
    }

    private SellerApplicationAiReview review(String email, String content) throws Exception {
        var application = new SellerApplicationDetail(42L, 10L, 1234567890L, "테스트 식당",
                "대표자", "서울", "02-123-4567", email, "PENDING", null, null);
        var mapper = new ObjectMapper();
        var client = new OpenAiReviewClientImpl(mapper);
        ReflectionTestUtils.setField(client, "apiKey", "test");
        ReflectionTestUtils.setField(client, "model", "test");
        var service = new ReviewSellerApplicationService(id -> Optional.of(application),
                new OpenAiSellerApplicationReviewAdapter(client));
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var message = Map.of("message", Map.of("content", content));
        String json = mapper.writeValueAsString(Map.of("choices", List.of(message)));
        server.expect(anything()).andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
        var http = builder.build();
        try (var factory = mockStatic(RestClient.class)) {
            factory.when(RestClient::create).thenReturn(http);
            var result = service.reviewApplication(42L);
            server.verify();
            return result;
        }
    }
}
