package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalRequestNotificationPort;
import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationApprovalPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplication;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RequestSellerApplicationApprovalServiceTest {

    private final SellerApplicationApprovalPort approvalPort =
            mock(SellerApplicationApprovalPort.class);

    private final ApprovalRequestNotificationPort notificationPort =
            mock(ApprovalRequestNotificationPort.class);

    private final RequestSellerApplicationApprovalService service =
            new RequestSellerApplicationApprovalService(
                    approvalPort,
                    notificationPort
            );

    // 검증 대상 — 승인 요청 상태를 저장한 후 알림을 예약한다.
    @Test
    void requestsApprovalSuccessfully() {

        // Given — 대기 상태의 신청서가 존재한다.
        SellerApplication application = new SellerApplication(
                42L,
                SellerApplicationStatus.PENDING
        );

        SellerApplication requested = new SellerApplication(
                42L,
                SellerApplicationStatus.APPROVAL_REQUESTED
        );

        SellerApplicationDetail saved = new SellerApplicationDetail(
                42L, 20L, 1234567890L, "테스트 식당", "대표자",
                "서울", "02-123-4567", "owner@example.com",
                "APPROVAL_REQUESTED", null, null
        );

        when(approvalPort.loadActiveById(42L))
                .thenReturn(Optional.of(application));

        when(approvalPort.save(requested))
                .thenReturn(saved);

        // When — 10번 사용자가 승인 요청을 진행한다.
        service.requestApproval(42L, 10L);

        // Then — 조회, 상태 저장, 알림 예약 순서로 실행된다.
        InOrder order = inOrder(approvalPort, notificationPort);

        order.verify(approvalPort).loadActiveById(42L);
        order.verify(approvalPort).save(requested);
        order.verify(notificationPort).notifyAfterCommit(10L, saved);
    }

    // 검증 대상 — 활성 신청서가 없으면 저장과 알림 예약을 생략한다.
    @Test
    void failsWhenApplicationDoesNotExist() {

        // Given — 활성 신청서가 없다.
        when(approvalPort.loadActiveById(42L))
                .thenReturn(Optional.empty());

        // When — 승인 요청을 시도한다.
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.requestApproval(42L, 10L)
        );

        // Then — 신청서 없음 예외가 발생한다.
        assertEquals(
                ErrorCode.APPLICATION_NOT_FOUND,
                exception.getErrorCode()
        );

        verify(approvalPort, never()).save(any());
        verifyNoInteractions(notificationPort);
    }

    // 검증 대상 — 이미 승인된 신청서는 다시 승인 요청할 수 없다.
    @Test
    void failsWhenApplicationAlreadyApproved() {

        // Given — 이미 승인 완료된 신청서다.
        SellerApplication application = new SellerApplication(
                42L,
                SellerApplicationStatus.APPROVED
        );

        when(approvalPort.loadActiveById(42L))
                .thenReturn(Optional.of(application));

        // When — 승인 요청을 다시 시도한다.
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.requestApproval(42L, 10L)
        );

        // Then — 상태 오류가 발생하고 저장 및 알림을 진행하지 않는다.
        assertEquals(
                ErrorCode.INVALID_APPLICATION_STATUS,
                exception.getErrorCode()
        );

        verify(approvalPort, never()).save(any());
        verifyNoInteractions(notificationPort);
    }
}