package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface ApprovalRequestNotificationPort {
    void notifyAfterCommit(Long userId, SellerApplicationDetail application);
}
