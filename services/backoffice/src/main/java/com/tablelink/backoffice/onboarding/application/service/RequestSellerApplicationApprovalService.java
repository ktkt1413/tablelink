package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.in.RequestSellerApplicationApprovalUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalRequestNotificationPort;
import com.tablelink.backoffice.onboarding.application.port.out.RequestSellerApplicationApprovalPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RequestSellerApplicationApprovalService
        implements RequestSellerApplicationApprovalUseCase {

    private final RequestSellerApplicationApprovalPort approvalPort;
    private final ApprovalRequestNotificationPort notificationPort;

    @Override
    @Transactional
    public void requestApproval(Long id, Long userId) {
        SellerApplicationDetail application = approvalPort
                .markActiveApplicationAsApprovalRequested(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));

        notificationPort.notifyAfterCommit(userId, application);
    }
}