package com.tablelink.backoffice.onboarding.service;

import com.tablelink.backoffice.onboarding.dtos.OnboardingAiReviewResponseDto;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import com.tablelink.backoffice.client.dtos.AiReviewResult;
import com.tablelink.backoffice.client.OpenAiReviewClient;
import com.tablelink.backoffice.common.enums.SellerApplicationStatus;
import com.tablelink.backoffice.common.enums.BusinessType;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class OnboardingAiServiceTest {

    @Mock
    private SellerApplicationRepository repository;

    @Mock
    private OpenAiReviewClient openAiReviewClient;

    @InjectMocks
    private OnboardingAiService onboardingAiService;

    @Test
    void reviewApplicationThrowsApplicationNotFoundWhenApplicationDoesNotExist() {
        given(repository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> onboardingAiService.reviewApplication(1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.APPLICATION_NOT_FOUND);
    }

    @Test
    void reviewApplicationReturnsAiReviewDtoWhenApplicationExists() {
        SellerApplication sellerApplication = createApplication();
        AiReviewResult result = new AiReviewResult(
                "서울 강남구 소재 음식점 등록 신청입니다.",
                List.of("승인 사유 1", "승인 사유 2", "승인 사유 3"),
                List.of()
        );

        given(repository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(sellerApplication));
        given(openAiReviewClient.review(sellerApplication)).willReturn(result);

        OnboardingAiReviewResponseDto response = onboardingAiService.reviewApplication(1L);

        assertThat(response.getApplicationId()).isEqualTo(1L);
        assertThat(response.getSummary()).isEqualTo("서울 강남구 소재 음식점 등록 신청입니다.");
        assertThat(response.getApprovalReasons()).hasSize(3);
        assertThat(response.getRejectionReasons()).isEmpty();
    }

    @Test
    void reviewApplicationReturnsOnlyRejectionReasonsWhenBothDirectionsExist() {
        SellerApplication sellerApplication = createApplication();
        AiReviewResult result = new AiReviewResult(
                "서울 강남구 소재 음식점 등록 신청입니다.",
                List.of("승인 사유 1", "승인 사유 2", "승인 사유 3"),
                List.of("반려 사유 1", "반려 사유 2", "반려 사유 3")
        );

        given(repository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(sellerApplication));
        given(openAiReviewClient.review(sellerApplication)).willReturn(result);

        OnboardingAiReviewResponseDto response = onboardingAiService.reviewApplication(1L);

        assertThat(response.getApprovalReasons()).isEmpty();
        assertThat(response.getRejectionReasons()).hasSize(3);
    }

    @Test
    void reviewApplicationWrapsOpenAiFailureAsBusinessException() {
        SellerApplication sellerApplication = createApplication();

        given(repository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(sellerApplication));
        given(openAiReviewClient.review(sellerApplication))
                .willThrow(new BusinessException(ErrorCode.AI_REVIEW_FAILED));

        assertThatThrownBy(() -> onboardingAiService.reviewApplication(1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.AI_REVIEW_FAILED);
    }

    private SellerApplication createApplication() {
        return SellerApplication.builder()
                .id(1L)
                .sellerId(10L)
                .registrationNumber(1234567890L)
                .businessName("강남 한식당")
                .owner("홍길동")
                .businessType(BusinessType.RESTAURANT)
                .address("서울 강남구")
                .contactNumber("010-1234-5678")
                .email("owner@example.com")
                .status(SellerApplicationStatus.APPROVAL_REQUESTED)
                .build();
    }
}
