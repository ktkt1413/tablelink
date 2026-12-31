package com.tablelink.backoffice.onboarding.infrastructure.client.openai;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OpenAiReviewClientImpl implements OpenAiReviewClient {

    private static final String OPENAI_CHAT_COMPLETIONS_URL = "https://api.openai.com/v1/chat/completions";

    private final ObjectMapper objectMapper;

    @Value("${openai.api-key:}")
    private String apiKey;

    @Value("${openai.model:gpt-5.4-mini}")
    private String model;

    @Override
    public AiReviewResult review(SellerApplicationDetail application) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new BusinessException(ErrorCode.AI_REVIEW_FAILED, "OpenAI API key가 설정되지 않았습니다.");
        }

        try {
            OpenAiChatResponse response = RestClient.create()
                    .post()
                    .uri(OPENAI_CHAT_COMPLETIONS_URL)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createRequest(application))
                    .retrieve()
                    .body(OpenAiChatResponse.class);

            String content = extractContent(response);
            return parseResult(content);
        } catch (RestClientException e) {
            throw new BusinessException(ErrorCode.AI_REVIEW_FAILED, "OpenAI API 호출에 실패했습니다.");
        }
    }

    private OpenAiChatRequest createRequest(SellerApplicationDetail application) {
        return new OpenAiChatRequest(
                model,
                List.of(
                        new OpenAiMessage("system", createSystemPrompt()),
                        new OpenAiMessage("user", createUserPrompt(application))
                ),
                Map.of("type", "json_object")
        );
    }

    private String createSystemPrompt() {
        return """
                당신은 백오피스 관리자의 신청서 검토를 돕는 보조 AI입니다.
                AI는 최종 승인 또는 반려 판단을 하지 않습니다.
                관리자가 참고할 수 있도록 신청 정보를 요약하고, 승인 사유 후보 또는 반려 사유 후보 중 하나만 제안합니다.
                신청 정보에 주요 누락 또는 보완 필요 사항이 있으면 rejectionReasons만 작성하고 approvalReasons는 빈 배열로 두세요.
                주요 누락 사항이 명확하지 않으면 approvalReasons만 작성하고 rejectionReasons는 빈 배열로 두세요.
                확정적인 표현을 피하고, "확인이 필요합니다", "검토할 수 있습니다", "보완 요청을 고려할 수 있습니다"처럼 보조적인 표현을 사용하세요.
                모든 응답은 한국어로 작성하세요.
                반드시 아래 JSON 형식만 응답하세요.
                {
                  "summary": "신청서 요약 1개",
                  "approvalReasons": ["승인 사유 후보 1", "승인 사유 후보 2", "승인 사유 후보 3"],
                  "rejectionReasons": []
                }
                또는
                {
                  "summary": "신청서 요약 1개",
                  "approvalReasons": [],
                  "rejectionReasons": ["반려 사유 후보 1", "반려 사유 후보 2", "반려 사유 후보 3"]
                }
                """;
    }

    private String createUserPrompt(SellerApplicationDetail application) {
        return """
                다음 음식점 입점 신청서를 검토 보조 관점에서 분석하세요.

                신청서 ID: %d
                판매자 ID: %s
                사업자 등록번호: %s
                사업장명: %s
                대표자명: %s
                주소: %s
                연락처: %s
                이메일: %s
                현재 상태: %s
                """.formatted(
                application.id(),
                valueOf(application.sellerId()),
                valueOf(application.registrationNumber()),
                valueOf(application.businessName()),
                valueOf(application.owner()),
                valueOf(application.address()),
                valueOf(application.contactNumber()),
                valueOf(application.email()),
                valueOf(application.status())
        );
    }

    private String extractContent(OpenAiChatResponse response) {
        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new BusinessException(ErrorCode.AI_REVIEW_FAILED, "OpenAI 응답이 비어 있습니다.");
        }

        OpenAiMessage message = response.choices().get(0).message();
        if (message == null || message.content() == null || message.content().isBlank()) {
            throw new BusinessException(ErrorCode.AI_REVIEW_FAILED, "OpenAI 응답 내용이 비어 있습니다.");
        }
        return message.content();
    }

    private AiReviewResult parseResult(String content) {
        try {
            JsonNode root = objectMapper.readTree(content);
            String summary = root.path("summary").asText(null);
            List<String> approvalReasons = readStringList(root.path("approvalReasons"));
            List<String> rejectionReasons = readStringList(root.path("rejectionReasons"));

            if (summary == null) {
                return new AiReviewResult(null, List.of(), List.of());
            }

            return new AiReviewResult(summary, approvalReasons, rejectionReasons);
        } catch (JsonProcessingException e) {
            return new AiReviewResult(null, List.of(), List.of());
        }
    }

    private List<String> readStringList(JsonNode node) {
        if (!node.isArray()) {
            return List.of();
        }
        return objectMapper.convertValue(
                node,
                objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)
        );
    }

    private String valueOf(Object value) {
        return value == null ? "미입력" : String.valueOf(value);
    }

    private record OpenAiChatRequest(
            String model,
            List<OpenAiMessage> messages,
            Map<String, String> response_format
    ) {
    }

    private record OpenAiMessage(String role, String content) {
    }

    private record OpenAiChatResponse(List<OpenAiChoice> choices) {
    }

    private record OpenAiChoice(OpenAiMessage message) {
    }
}
