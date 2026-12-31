package com.tablelink.backoffice.onboarding.domain.policy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import com.tablelink.backoffice.onboarding.domain.exception.InvalidApplicationStatusException;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplication;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SellerApplicationApprovalPolicyTest {

    // 검증 대상 — 승인 요청된 신청서는 승인 처리 상태로 전환할 수 있다.
    @Test
    void startsApprovalWhenRequested() {

        // Given — 승인 요청 상태의 신청서를 생성한다.
        SellerApplication application = new SellerApplication(
                42L,
                SellerApplicationStatus.APPROVAL_REQUESTED
        );

        // When — 승인 처리를 시작한다.
        SellerApplication result =
                SellerApplicationApprovalPolicy.startApproval(application);

        // Then — 승인 처리 상태로 변경되며 기존 객체는 유지된다.
        assertEquals(SellerApplicationStatus.APPROVING, result.status());
        assertEquals(SellerApplicationStatus.APPROVAL_REQUESTED, application.status());
        assertEquals(42L, result.id());
    }

    // 검증 대상 — 승인 처리 중인 신청서는 승인 완료할 수 있다.
    @Test
    void approvesWhenApproving() {

        // Given — 승인 처리 중인 신청서다.
        SellerApplication application = new SellerApplication(
                42L,
                SellerApplicationStatus.APPROVING
        );

        // When — 승인을 완료한다.
        SellerApplication result =
                SellerApplicationApprovalPolicy.approve(application);

        // Then — 승인 완료 상태로 변경된다.
        assertEquals(SellerApplicationStatus.APPROVED, result.status());
    }

    // 검증 대상 — 외부 등록 실패 시 승인 실패 상태로 전환할 수 있다.
    @Test
    void failsWhenApproving() {

        // Given — 승인 처리 중인 신청서다.
        SellerApplication application = new SellerApplication(
                42L,
                SellerApplicationStatus.APPROVING
        );

        // When — 승인 실패 처리를 수행한다.
        SellerApplication result =
                SellerApplicationApprovalPolicy.failApproval(application);

        // Then — 승인 실패 상태를 반환한다.
        assertEquals(SellerApplicationStatus.APPROVAL_FAILED, result.status());
    }

    // 검증 대상 — 승인 요청 상태의 신청서는 거절할 수 있다.
    @Test
    void rejectsWhenRequested() {

        // Given — 승인 요청 상태의 신청서다.
        SellerApplication application = new SellerApplication(
                42L,
                SellerApplicationStatus.APPROVAL_REQUESTED
        );

        // When — 신청서를 거절한다.
        SellerApplication result =
                SellerApplicationApprovalPolicy.reject(application);

        // Then — 거절 상태로 변경된다.
        assertEquals(SellerApplicationStatus.REJECTED, result.status());
    }

    // 검증 대상 — 승인 요청 전 상태에서는 승인 처리를 시작할 수 없다.
    @Test
    void cannotStartApprovalWhenPending() {

        // Given — 대기 상태의 신청서다.
        SellerApplication application = new SellerApplication(
                42L,
                SellerApplicationStatus.PENDING
        );

        // When — 승인 처리를 시도한다.
        InvalidApplicationStatusException exception = assertThrows(
                InvalidApplicationStatusException.class,
                () -> SellerApplicationApprovalPolicy.startApproval(application)
        );

        // Then — 상태 전이 예외가 발생한다.
        assertEquals(
                "승인 요청된 신청서만 승인 처리할 수 있습니다.",
                exception.getMessage()
        );
    }
    // 검증 대상 — 대기, 반려, 승인 실패 상태에서는 승인 요청이 가능하다.
    @ParameterizedTest
    @EnumSource(
            value = SellerApplicationStatus.class,
            names = {"PENDING", "REJECTED", "APPROVAL_FAILED"}
    )
    void requestsApprovalWhenStatusIsAllowed(
            SellerApplicationStatus status
    ) {
        // Given — 승인 요청이 가능한 상태의 신청서를 생성한다.
        SellerApplication application = new SellerApplication(42L, status);

        // When — 승인 요청 정책을 실행한다.
        SellerApplication result =
                SellerApplicationApprovalPolicy.requestApproval(application);

        // Then — 승인 요청 상태로 변경되고 기존 객체의 상태는 유지된다.
        assertEquals(SellerApplicationStatus.APPROVAL_REQUESTED, result.status());
        assertEquals(status, application.status());
        assertEquals(42L, result.id());
    }
    // 검증 대상 — 중복 승인 요청 및 승인 완료 후 재요청을 차단한다.
    @ParameterizedTest
    @EnumSource(
            value = SellerApplicationStatus.class,
            names = {"APPROVAL_REQUESTED", "APPROVING", "APPROVED"}
    )
    void rejectsApprovalRequestWhenStatusIsInvalid(
            SellerApplicationStatus status
    ) {
        // Given — 승인 요청이 불가능한 상태의 신청서를 생성한다.
        SellerApplication application = new SellerApplication(42L, status);

        // When — 승인 요청을 시도한다.
        InvalidApplicationStatusException exception = assertThrows(
                InvalidApplicationStatusException.class,
                () -> SellerApplicationApprovalPolicy.requestApproval(application)
        );

        // Then — 상태 전이 예외가 발생하고 기존 상태는 유지된다.
        assertEquals(
                "현재 상태에서는 승인 요청을 할 수 없습니다.",
                exception.getMessage()
        );
        assertEquals(status, application.status());
    }
}