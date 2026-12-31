package com.tablelink.backoffice.onboarding.presentation.controller;

import com.tablelink.backoffice.onboarding.application.port.in.ReviewSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationAiReview;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OnboardingAiControllerTest {

    private final ReviewSellerApplicationUseCase reviewUseCase =
            mock(ReviewSellerApplicationUseCase.class);

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new OnboardingAiController(reviewUseCase))
            .build();

    // 검증 대상 — 기존 두 API 경로가 동일한 AI 심사 결과를 반환한다.
    @ParameterizedTest
    @ValueSource(strings = {
            "/backoffice/applications/42/ai-review",
            "/backOffice/application/42/ai-review"
    })
    void returnsAiReviewForBothEndpoints(String url) throws Exception {

        // Given — 42번 신청서의 AI 심사 결과를 준비한다.
        SellerApplicationAiReview review = new SellerApplicationAiReview(
                42L,
                "음식점 입점 신청입니다.",
                List.of("사업자 정보가 확인됩니다."),
                List.of()
        );

        when(reviewUseCase.reviewApplication(42L))
                .thenReturn(review);

        // When — AI 심사 API를 호출한다.
        var result = mockMvc.perform(post(url));

        // Then — HTTP 상태와 응답 데이터를 검증한다.
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value(42))
                .andExpect(jsonPath("$.summary").value("음식점 입점 신청입니다."))
                .andExpect(jsonPath("$.approvalReasons[0]")
                        .value("사업자 정보가 확인됩니다."))
                .andExpect(jsonPath("$.rejectionReasons").isEmpty());

        verify(reviewUseCase).reviewApplication(42L);
    }
}