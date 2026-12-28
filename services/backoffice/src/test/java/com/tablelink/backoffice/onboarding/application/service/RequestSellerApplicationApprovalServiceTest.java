package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalRequestNotificationPort;
import com.tablelink.backoffice.onboarding.application.port.out.RequestSellerApplicationApprovalPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RequestSellerApplicationApprovalServiceTest {

    private final RequestSellerApplicationApprovalPort approvalPort =
            mock(RequestSellerApplicationApprovalPort.class);
    private final ApprovalRequestNotificationPort notificationPort =
            mock(ApprovalRequestNotificationPort.class);
    private final RequestSellerApplicationApprovalService service =
            new RequestSellerApplicationApprovalService(approvalPort, notificationPort);

    // 검증 대상 — 상태 변경이 성공한 뒤 요청자 ID와 저장 결과로 알림을 예약한다.
    @Test
    void requestsNotificationAfterUpdatingApplication() {
        // Given — 저장 포트가 승인 요청 상태로 바뀐 42번 신청서를 반환한다.
        SellerApplicationDetail saved = new SellerApplicationDetail(
                42L, 20L, 1234567890L, "테스트 식당", "대표자",
                "RESTAURANT", "서울", "02-123-4567", "owner@example.com",
                "APPROVAL_REQUESTED", LocalDateTime.of(2026, 1, 1, 12, 0), null
        );
        when(approvalPort.markActiveApplicationAsApprovalRequested(42L))
                .thenReturn(Optional.of(saved));

        // When — 10번 사용자가 42번 신청서의 승인을 요청한다.
        service.requestApproval(42L, 10L);

        // Then — 상태 변경 포트를 먼저 호출하고 그 결과를 알림 포트에 넘긴다.
        InOrder order = inOrder(approvalPort, notificationPort);
        order.verify(approvalPort).markActiveApplicationAsApprovalRequested(42L);
        order.verify(notificationPort).notifyAfterCommit(10L, saved);
    }

    // 검증 대상 — 활성 신청서가 없으면 예외를 발생시키고 알림을 예약하지 않는다.
    @Test
    void skipsNotificationWhenActiveApplicationIsMissing() {
        // Given — 저장 포트가 42번 활성 신청서를 찾지 못한다.
        when(approvalPort.markActiveApplicationAsApprovalRequested(42L))
                .thenReturn(Optional.empty());

        // When / Then — 승인 요청을 실행하면 예외가 발생한다.
        assertThrows(BusinessException.class, () -> service.requestApproval(42L, 10L));

        // Then — 상태 변경을 시도했으며 알림 포트를 호출하지 않았다.
        verify(approvalPort).markActiveApplicationAsApprovalRequested(42L);
        verifyNoInteractions(notificationPort);
    }
}