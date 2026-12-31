package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.onboarding.application.access.SellerAccess;

import com.tablelink.backoffice.onboarding.application.command.CreateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.port.out.CreateSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.port.out.CreateSellerApplicationPort.NewApplication;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateSellerApplicationServiceTest {

    // 검증 대상 — 판매자 ID 지정 여부와 관계없이 신규 신청서는 대기 상태로 저장을 요청한다.
    @ParameterizedTest
    @CsvSource({
            "MASTER, 20, 20",
            "MASTER, , 10",
            "SELLER, 10, 10",
            "SELLER, , 10"
    })
    void createUsesRequestedSellerIdOrFallsBackToUserId(
            SellerAccess.Role role,
            Long requestedSellerId,
            Long expectedSellerId
    ) {
        // Given — 로그인한 사용자 ID는 10이며 요청 판매자 ID는 역할별 허용 값 또는 null이다.
        CreateSellerApplicationPort port =
                mock(CreateSellerApplicationPort.class);

        CreateSellerApplicationService service =
                new CreateSellerApplicationService(port);

        CreateSellerApplicationCommand command =
                new CreateSellerApplicationCommand(
                        new SellerAccess(10L, role), requestedSellerId, 1234567890L,
                        "테스트 식당", "대표자",
                        "서울", "02-123-4567", "owner@example.com"
                );

        SellerApplicationDetail savedDetail =
                new SellerApplicationDetail(
                        42L, expectedSellerId, 1234567890L,
                        "테스트 식당", "대표자",
                        "서울", "02-123-4567", "owner@example.com",
                        "PENDING",
                        LocalDateTime.of(2026, 1, 1, 12, 0),
                        null
                );

        when(port.insert(any(NewApplication.class)))
                .thenReturn(savedDetail);

        // When — 실제 신청서 생성 서비스를 실행한다.
        SellerApplicationDetail result = service.create(command);

        // Then — 저장 요청에 전달된 신청서 객체를 가져온다.
        ArgumentCaptor<NewApplication> captor =
                ArgumentCaptor.forClass(NewApplication.class);

        verify(port).insert(captor.capture());

        // 판매자 ID가 올바르게 결정됐는지 검증한다.
        assertEquals(expectedSellerId, captor.getValue().sellerId());

        // 신규 신청서의 초기 상태가 대기 상태인지 검증한다.
        assertEquals(
                SellerApplicationStatus.PENDING,
                captor.getValue().status()
        );

        // 저장 Port의 반환 결과가 그대로 전달되는지 검증한다.
        assertSame(savedDetail, result);
    }
}
