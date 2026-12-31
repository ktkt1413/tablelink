package com.tablelink.backoffice.onboarding.domain.policy;

import com.tablelink.backoffice.onboarding.domain.policy.SellerApplicationReviewPolicy.ApplicationInfo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.tablelink.backoffice.onboarding.domain.policy.SellerApplicationReviewPolicy.evaluate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SellerApplicationReviewPolicyTest {

    private ApplicationInfo info(String email) {
        return new ApplicationInfo(1234567890L, "식당", "대표자", "서울", "02-123-4567", email);
    }

    // 검증 대상 — 필수 정보가 누락되면 AI 거절 사유를 우선한다.
    @Test
    void usesRejectionReasonsWhenMissingInformation() {
        // Given — 이메일이 비어 있다.
        var application = info(" ");
        // When — 승인과 거절 사유가 모두 들어온다.
        var result = evaluate(application, "요약", List.of("승인"), List.of("주소 재확인"));
        // Then — 거절 사유만 표시한다.
        assertTrue(result.approvalReasons().isEmpty());
        assertEquals(List.of("주소 재확인", "", ""), result.rejectionReasons());
    }

    // 검증 대상 — 거절 사유가 공백이면 누락 정보로 사유를 생성한다.
    @Test
    void generatesMissingFieldReasons() {
        // Given — 사업자 등록번호와 이메일이 없다.
        var application = new ApplicationInfo(null, "식당", "대표자", "서울", "연락처", null);
        // When — 유효한 거절 사유가 없다.
        var result = evaluate(application, "요약", null, List.of(" "));
        // Then — 누락된 필드 순서대로 사유가 생성된다.
        assertEquals(List.of("사업자 등록 정보 확인이 필요합니다.",
                "이메일 정보 확인이 필요합니다.", ""), result.rejectionReasons());
    }

    // 검증 대상 — 필수 정보가 모두 있고 AI 승인 사유가 없으면 기본 사유를 사용한다.
    @Test
    void generatesApprovalReasonsWhenComplete() {
        // Given — 필수 정보를 모두 입력했다.
        var application = info("a@example.com");
        // When — 유효한 사유가 없다.
        var result = evaluate(application, "요약", null, List.of(" "));
        // Then — 기본 승인 사유 세 개와 빈 거절 목록을 반환한다.
        assertEquals(3, result.approvalReasons().size());
        assertTrue(result.approvalReasons().stream().noneMatch(String::isBlank));
        assertTrue(result.rejectionReasons().isEmpty());
    }

    // 검증 대상 — 공백을 제외하고 앞의 세 사유만 반환한다.
    @Test
    void limitsReasons() {
        // Given — 필수 정보와 네 개의 유효한 사유가 있다.
        var application = info("a@example.com");
        // When — 공백이 섞인 사유를 검토한다.
        var result = evaluate(application, "요약", List.of("A", " ", "B", "C", "D"), null);
        // Then — 기존 순서를 유지한다.
        assertEquals(List.of("A", "B", "C"), result.approvalReasons());
    }

    // 검증 대상 — 요약이 없는 응답은 사유도 사용하지 않는다.
    @Test
    void missingSummaryDiscardsAiReasons() {
        // Given — 이메일이 없다.
        var application = info(null);
        // When — 요약이 빠진 AI 응답을 받는다.
        var result = evaluate(application, null, null, List.of("AI 사유"));
        // Then — 신청서에서 요약과 사유를 다시 생성한다.
        assertTrue(result.summary().contains("서울"));
        assertEquals("이메일 정보 확인이 필요합니다.", result.rejectionReasons().get(0));
    }
}
