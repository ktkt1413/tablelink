package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.onboarding.application.port.out.DeleteSellerApplicationPort;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeleteSellerApplicationServiceTest {

    private final DeleteSellerApplicationPort deletePort =
            mock(DeleteSellerApplicationPort.class);
    private final DeleteSellerApplicationService service =
            new DeleteSellerApplicationService(deletePort);

    // 검증 대상 — 활성 신청서를 삭제하면 유스케이스가 예외 없이 끝난다.
    @Test
    void deleteByIdCompletesWhenActiveApplicationIsDeleted() {
        // Given — 저장 Port가 삭제 성공을 반환하도록 설정
        when(deletePort.deleteActiveById(42L)).thenReturn(true);
        // When & Then — 삭제를 실행하고 예외 없이 끝나는지 확인
        assertDoesNotThrow(() -> service.deleteById(42L));
        // Then — 올바른 신청서 ID로 삭제를 요청했는지 확인
        verify(deletePort).deleteActiveById(42L);
    }
    // 검증 대상 — 활성 신청서를 찾을 수 없으면 업무 예외가 발생한다.
    @Test
    void deleteByIdThrowsWhenActiveApplicationIsMissing() {
        // Given — 저장 Port가 삭제할 활성 신청서를 찾지 못한 상황을 설정
        when(deletePort.deleteActiveById(42L)).thenReturn(false);
        // When & Then — 삭제를 실행하고 업무 예외가 발생하는지 확인
        assertThrows(BusinessException.class, () -> service.deleteById(42L));
        // Then — 올바른 신청서 ID로 삭제를 요청했는지 확인
        verify(deletePort).deleteActiveById(42L);
    }
}