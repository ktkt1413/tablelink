package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.client.OpenAiReviewClient;
import com.tablelink.backoffice.client.dtos.AiReviewResult;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.onboarding.infrastructure.client.OpenAiSellerApplicationReviewAdapter;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ReviewSellerApplicationServiceTest {

    private final SellerApplicationRepository repository =
            mock(SellerApplicationRepository.class);
    private final OpenAiReviewClient openAiReviewClient = mock(OpenAiReviewClient.class);
    private final ReviewSellerApplicationService service = new ReviewSellerApplicationService(
            new OpenAiSellerApplicationReviewAdapter(repository, openAiReviewClient)
    );

    // 검증 대상 — 활성 신청서가 없으면 예외를 반환하고 AI를 호출하지 않는다.
    @Test
    void skipsAiReviewWhenApplicationIsMissing() {
        // Given — 42번 활성 신청서가 없다.
        when(repository.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.empty());

        // When — 42번 신청서의 AI 심사를 요청한다.
        BusinessException exception = assertThrows(
                BusinessException.class, () -> service.reviewApplication(42L)
        );

        // Then — 신청서 없음 오류가 발생하고 OpenAI 호출 기록은 없다.
        assertEquals(ErrorCode.APPLICATION_NOT_FOUND, exception.getErrorCode());
        verifyNoInteractions(openAiReviewClient);
    }

    // 검증 대상 — 승인과 반려 사유가 모두 있으면 반려 사유만 반환한다.
    @Test
    void keepsRejectionReasonsWhenBothDirectionsExist() {
        // Given — AI가 양쪽 사유를 모두 반환한다.
        SellerApplication application = givenActiveApplication();
        when(openAiReviewClient.review(application)).thenReturn(new AiReviewResult(
                "추가 확인이 필요한 신청서입니다.",
                List.of("상호명이 입력됐습니다."),
                List.of("연락처 확인이 필요합니다.")
        ));

        // When — AI 심사를 요청한다.
        SellerApplicationAiReview result = service.reviewApplication(42L);

        // Then — 신청서 ID와 요약을 유지하고 반려 사유만 반환한다.
        assertEquals(42L, result.applicationId());
        assertEquals("추가 확인이 필요한 신청서입니다.", result.summary());
        assertTrue(result.approvalReasons().isEmpty());
        assertEquals(List.of("연락처 확인이 필요합니다."), result.rejectionReasons());
    }

    // 검증 대상 — 반려 사유가 공백뿐이면 유효한 승인 사유를 반환한다.
    @Test
    void keepsApprovalReasonsWhenRejectionReasonsAreBlank() {
        // Given — 유효한 승인 사유와 공백인 반려 사유가 반환된다.
        SellerApplication application = givenActiveApplication();
        when(openAiReviewClient.review(application)).thenReturn(new AiReviewResult(
                "기본 정보가 입력됐습니다.", List.of("상호명이 입력됐습니다."), List.of(" ")
        ));

        // When — AI 심사를 요청한다.
        SellerApplicationAiReview result = service.reviewApplication(42L);

        // Then — 승인 사유만 남는다.
        assertEquals(List.of("상호명이 입력됐습니다."), result.approvalReasons());
        assertTrue(result.rejectionReasons().isEmpty());
    }

    // 검증 대상 — 유효한 사유가 하나도 없으면 두 목록을 빈 리스트로 반환한다.
    @Test
    void returnsEmptyListsWhenNeitherDirectionHasReasons() {
        // Given — AI 응답에 유효한 사유가 없다.
        SellerApplication application = givenActiveApplication();
        when(openAiReviewClient.review(application))
                .thenReturn(new AiReviewResult("판단 사유 없음", null, List.of(" ")));

        // When — AI 심사를 요청한다.
        SellerApplicationAiReview result = service.reviewApplication(42L);

        // Then — 두 사유 목록 모두 비어 있다.
        assertTrue(result.approvalReasons().isEmpty());
        assertTrue(result.rejectionReasons().isEmpty());
    }

    // 검증 대상 — OpenAI 클라이언트가 던진 심사 실패 예외를 호출자에게 전달한다.
    @Test
    void propagatesAiReviewFailure() {
        // Given — 활성 신청서는 있지만 OpenAI 클라이언트가 심사 실패를 반환한다.
        SellerApplication application = givenActiveApplication();
        when(openAiReviewClient.review(application))
                .thenThrow(new BusinessException(ErrorCode.AI_REVIEW_FAILED));

        // When — AI 심사를 요청한다.
        BusinessException exception = assertThrows(
                BusinessException.class, () -> service.reviewApplication(42L)
        );

        // Then — 심사 실패 오류 코드가 유지된다.
        assertEquals(ErrorCode.AI_REVIEW_FAILED, exception.getErrorCode());
    }

    private SellerApplication givenActiveApplication() {
        SellerApplication application = SellerApplication.builder()
                .id(42L)
                .build();

        when(repository.findByIdAndDeletedAtIsNull(42L))
                .thenReturn(Optional.of(application));
        return application;
    }
}