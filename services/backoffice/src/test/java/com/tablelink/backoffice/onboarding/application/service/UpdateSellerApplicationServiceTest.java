package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.port.out.UpdateSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpdateSellerApplicationServiceTest {

    private final UpdateSellerApplicationPort updatePort =
            mock(UpdateSellerApplicationPort.class);
    private final UpdateSellerApplicationService service =
            new UpdateSellerApplicationService(updatePort);

    private final UpdateSellerApplicationCommand command =
            new UpdateSellerApplicationCommand(
                    42L, 1234567890L, "수정한 식당", "대표자",
                    "서울", "02-123-4567", "owner@example.com"
            );

    // 검증 대상 — 수정 요청을 저장 Port에 전달하고 수정 결과를 반환한다.
    @Test
    void returnsUpdatedDetailWhenActiveApplicationExists() {
        // Given — 저장 Port가 42번 신청서의 수정 결과를 반환한다.
        SellerApplicationDetail expected = new SellerApplicationDetail(
                42L, 10L, 1234567890L, "수정한 식당", "대표자",
                "RESTAURANT", "서울", "02-123-4567", "owner@example.com",
                "PENDING", LocalDateTime.of(2026, 1, 1, 12, 0),
                LocalDateTime.of(2026, 1, 2, 12, 0)
        );
        when(updatePort.updateActive(command)).thenReturn(Optional.of(expected));

        // When — 수정 유스케이스를 실행한다.
        SellerApplicationDetail actual = service.update(command);

        // Then — 같은 수정 요청을 전달했고 기대한 상세 결과를 반환한다.
        verify(updatePort).updateActive(command);
        assertEquals(expected, actual);
    }

    // 검증 대상 — 활성 신청서를 찾을 수 없으면 APPLICATION_NOT_FOUND가 발생한다.
    @Test
    void throwsApplicationNotFoundWhenActiveApplicationIsMissing() {
        // Given — 저장 Port가 수정할 활성 신청서를 찾지 못한다.
        when(updatePort.updateActive(command)).thenReturn(Optional.empty());

        // When & Then — 수정 유스케이스를 실행해 업무 예외가 발생하는지 확인한다.
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.update(command)
        );

        // Then — 오류 코드와 저장 Port에 전달한 요청을 확인한다.
        assertEquals(ErrorCode.APPLICATION_NOT_FOUND, exception.getErrorCode());
        verify(updatePort).updateActive(command);
    }
}