package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.onboarding.application.command.CreateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.port.out.CreateSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.port.out.CreateSellerApplicationPort.NewApplication;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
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

    @ParameterizedTest
    @CsvSource({
            "20, 20",
            ", 10"
    })
    void createUsesRequestedSellerIdOrFallsBackToUserId(
            Long requestedSellerId,
            Long expectedSellerId
    ) {
        // Given — 로그인한 사용자 ID는 10이고, 요청의 판매자 ID는 null
        CreateSellerApplicationPort port = mock(CreateSellerApplicationPort.class);
        CreateSellerApplicationService service = new CreateSellerApplicationService(port);
        CreateSellerApplicationCommand command = new CreateSellerApplicationCommand(
                10L, requestedSellerId, 1234567890L, "테스트 식당", "대표자",
                "서울", "02-123-4567", "owner@example.com"
        );

        SellerApplicationDetail savedDetail = new SellerApplicationDetail(
                42L, expectedSellerId, 1234567890L, "테스트 식당", "대표자",
                "RESTAURANT", "서울", "02-123-4567", "owner@example.com",
                "PENDING", LocalDateTime.of(2026, 1, 1, 12, 0), null
        );
        when(port.insert(any(NewApplication.class))).thenReturn(savedDetail);

        // When — 실제 생성 서비스 실행
        SellerApplicationDetail result = service.create(command);

        // Then — 저장 요청에 사용자 ID가 들어갔는지, 저장 결과를 돌려주는지 확인
        ArgumentCaptor<NewApplication> captor = ArgumentCaptor.forClass(NewApplication.class);
        verify(port).insert(captor.capture());
        assertEquals(expectedSellerId, captor.getValue().sellerId());
        assertSame(savedDetail, result);
    }
}