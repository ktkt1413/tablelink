package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface ApprovalResultNotificationPort {

    void notifyApprovalAfterCommit(Long userId, SellerApplicationDetail application);

    void notifyRejectionAfterCommit(Long userId, SellerApplicationDetail application);
}