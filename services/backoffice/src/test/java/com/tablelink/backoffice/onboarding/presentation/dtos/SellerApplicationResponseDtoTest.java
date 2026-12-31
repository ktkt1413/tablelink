package com.tablelink.backoffice.onboarding.presentation.dtos;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SellerApplicationResponseDtoTest {

    // 검증 대상 — Application의 조회 결과를 응답 DTO로 변환한다.
    @Test
    void convertsDetailToResponseDto() {

        // Given — 승인 완료된 신청서 조회 결과를 준비한다.
        SellerApplicationDetail detail = new SellerApplicationDetail(
                42L,
                10L,
                1234567890L,
                "테스트 식당",
                "대표자",
                "서울",
                "02-123-4567",
                "owner@example.com",
                "APPROVED",
                null,
                null
        );

        // When — 조회 결과를 HTTP 응답 DTO로 변환한다.
        SellerApplicationResponseDto response =
                SellerApplicationResponseDto.fromDetail(detail);

        // Then — 신청서 정보와 상태 문자열이 동일하게 전달된다.
        assertAll(
                () -> assertEquals(42L, response.getId()),
                () -> assertEquals(10L, response.getSellerId()),
                () -> assertEquals("테스트 식당", response.getBusinessName()),
                () -> assertEquals("APPROVED", response.getStatus()),
                () -> assertEquals(detail.getClass(), SellerApplicationDetail.class)
        );
    }

    // 검증 대상 — 상태가 null인 경우에도 정상적으로 변환한다.
    @Test
    void convertsDetailWithNullStatus() {

        // Given — 상태가 없는 신청서 조회 결과를 준비한다.
        SellerApplicationDetail detail = new SellerApplicationDetail(
                42L,
                10L,
                null,
                "테스트 식당",
                "대표자",
                null,
                null,
                null,
                null,
                null,
                null
        );

        // When — 응답 DTO로 변환한다.
        SellerApplicationResponseDto response =
                SellerApplicationResponseDto.fromDetail(detail);

        // Then — 상태가 null로 유지된다.
        assertNull(response.getStatus());
    }
}