package com.tablelink.backoffice.onboarding.domain.policy;

import com.tablelink.backoffice.onboarding.domain.exception.InvalidApplicationStatusException;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplication;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus;

import static com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus.*;

public final class SellerApplicationApprovalPolicy {

    private SellerApplicationApprovalPolicy() {
    }

    public static SellerApplication startApproval(SellerApplication application) {
        return transition(
                application,
                APPROVAL_REQUESTED,
                APPROVING,
                "승인 요청된 신청서만 승인 처리할 수 있습니다."
        );
    }

    public static SellerApplication approve(SellerApplication application) {
        return transition(
                application,
                APPROVING,
                APPROVED,
                "승인 처리 중인 신청서만 승인 완료할 수 있습니다."
        );
    }

    public static SellerApplication failApproval(SellerApplication application) {
        return transition(
                application,
                APPROVING,
                APPROVAL_FAILED,
                "승인 처리 중인 신청서만 승인 실패 처리할 수 있습니다."
        );
    }

    public static SellerApplication reject(SellerApplication application) {
        return transition(
                application,
                APPROVAL_REQUESTED,
                REJECTED,
                "승인 요청된 신청서만 거절할 수 있습니다."
        );
    }

    private static SellerApplication transition(
            SellerApplication application,
            SellerApplicationStatus expectedStatus,
            SellerApplicationStatus nextStatus,
            String message
    ) {
        if (application.status() != expectedStatus) {
            throw new InvalidApplicationStatusException(message);
        }

        return application.withStatus(nextStatus);
    }
    public static SellerApplication requestApproval(
            SellerApplication application
    ) {
        SellerApplicationStatus status = application.status();

        if (status != PENDING
                && status != REJECTED
                && status != APPROVAL_FAILED) {

            throw new InvalidApplicationStatusException(
                    "현재 상태에서는 승인 요청을 할 수 없습니다."
            );
        }

        return application.withStatus(APPROVAL_REQUESTED);
    }
}