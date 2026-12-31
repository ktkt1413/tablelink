package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.application.port.out.LoadSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationAiReviewPort;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ReviewSellerApplicationServiceTest {

    private final LoadSellerApplicationPort loadPort = mock(LoadSellerApplicationPort.class);
    private final SellerApplicationAiReviewPort reviewPort = mock(SellerApplicationAiReviewPort.class);
    private final ReviewSellerApplicationService service =
            new ReviewSellerApplicationService(loadPort, reviewPort);

    // 검증 대상 — 활성 신청서가 없으면 예외를 반환하고 AI를 호출하지 않는다.
    @Test
    void skipsAiReviewWhenApplicationIsMissing() {
        // Given — 42번 활성 신청서가 없다.
        when(loadPort.findActiveById(42L)).thenReturn(Optional.empty());

        // When — 42번 신청서의 AI 심사를 요청한다.
        BusinessException exception = assertThrows(
                BusinessException.class, () -> service.reviewApplication(42L)
        );

        // Then — 신청서 없음 오류가 발생하고 AI 검토 포트 호출 기록은 없다.
        assertEquals(ErrorCode.APPLICATION_NOT_FOUND, exception.getErrorCode());
        verifyNoInteractions(reviewPort);
    }

    // 검증 대상 — 조회한 신청서를 검토 포트로 전달하고 정책 결과를 반환한다.
    @Test
    void reviewsLoadedApplication() {
        // Given — 필수 정보가 모두 있는 신청서와 AI 응답을 준비한다.
        var application = givenActiveApplication();
        when(reviewPort.review(application)).thenReturn(
                new SellerApplicationAiReview(42L, "요약", List.of("확인"), List.of(" "))
        );

        // When — 42번 신청서 검토를 요청한다.
        var result = service.reviewApplication(42L);

        // Then — 조회한 신청서를 전달하고 정리된 사유를 반환한다.
        verify(loadPort).findActiveById(42L);
        verify(reviewPort).review(application);
        assertEquals(new SellerApplicationAiReview(
                42L, "요약", List.of("확인", "", ""), List.of()
        ), result);
    }

    // 검증 대상 — AI 검토 포트가 던진 심사 실패 예외를 호출자에게 전달한다.
    @Test
    void propagatesAiReviewFailure() {
        // Given — 활성 신청서는 있지만 AI 검토 포트가 심사 실패를 반환한다.
        SellerApplicationDetail application = givenActiveApplication();
        when(reviewPort.review(application))
                .thenThrow(new BusinessException(ErrorCode.AI_REVIEW_FAILED));

        // When — AI 심사를 요청한다.
        BusinessException exception = assertThrows(
                BusinessException.class, () -> service.reviewApplication(42L)
        );

        // Then — 심사 실패 오류 코드가 유지된다.
        assertEquals(ErrorCode.AI_REVIEW_FAILED, exception.getErrorCode());
    }

    private SellerApplicationDetail givenActiveApplication() {
        SellerApplicationDetail application = new SellerApplicationDetail(
                42L, 10L, 1234567890L, "테스트 식당", "대표자",
                "서울", "02-123-4567", "owner@example.com", "PENDING", null, null
        );
        when(loadPort.findActiveById(42L)).thenReturn(Optional.of(application));
        return application;
    }
}
