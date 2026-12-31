package com.tablelink.backoffice.onboarding.presentation.dtos;

import com.tablelink.backoffice.onboarding.application.access.SellerAccess;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tablelink.backoffice.onboarding.application.command.CreateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SellerApplicationJpaEntityRequestDtoTest {

    private static final String REQUEST_WITHOUT_BUSINESS_TYPE = """
            {
                "registrationNumber": 1234567890,
                "businessName": "테스트 식당",
                "owner": "대표자",
                "address": "서울",
                "contactNumber": "02-123-4567",
                "email": "owner@example.com"
            }
            """;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 검증 대상 — 업종이 없는 생성 요청이 검증을 통과하고
    // 로그인 사용자 ID와 신청서 정보를 담은 생성 Command로 변환된다.
    @Test
    void convertsCreateRequestWithoutBusinessType() throws Exception {
        // Given — 업종 없이 필수 사업장 정보를 보낸 요청
        SellerApplicationRequestDto request = objectMapper.readValue(
                REQUEST_WITHOUT_BUSINESS_TYPE, SellerApplicationRequestDto.class
        );

        // When — 로그인 사용자 ID를 넣어 생성 Command로 변환
        CreateSellerApplicationCommand command = request.toCommand(new SellerAccess(10L, SellerAccess.Role.SELLER));

        // Then — 요청이 유효하고 생성 Command에 기대한 값이 들어 있다.
        assertRequestIsValid(request);
        assertEquals(
                new CreateSellerApplicationCommand(
                        new SellerAccess(10L, SellerAccess.Role.SELLER), null, 1234567890L, "테스트 식당", "대표자",
                        "서울", "02-123-4567", "owner@example.com"
                ),
                command
        );
    }

    // 검증 대상 — 업종이 없는 수정 요청이 검증을 통과하고
    // URL에서 받은 신청서 ID와 수정 정보를 담은 수정 Command로 변환된다.
    @Test
    void convertsUpdateRequestWithoutBusinessType() throws Exception {
        // Given — 업종 없이 필수 사업장 정보를 보낸 요청
        SellerApplicationRequestDto request = objectMapper.readValue(
                REQUEST_WITHOUT_BUSINESS_TYPE, SellerApplicationRequestDto.class
        );

        // When — URL에서 받은 신청서 ID를 넣어 수정 Command로 변환
        UpdateSellerApplicationCommand command = request.toUpdateCommand(42L);

        // Then — 요청이 유효하고 수정 Command에 기대한 값이 들어 있다.
        assertRequestIsValid(request);
        assertEquals(
                new UpdateSellerApplicationCommand(
                        42L, 1234567890L, "테스트 식당", "대표자",
                        "서울", "02-123-4567", "owner@example.com"
                ),
                command
        );
    }

    private void assertRequestIsValid(SellerApplicationRequestDto request) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(request);
            assertTrue(violations.isEmpty(), () -> "검증 오류: " + violations);
        }
    }
}
