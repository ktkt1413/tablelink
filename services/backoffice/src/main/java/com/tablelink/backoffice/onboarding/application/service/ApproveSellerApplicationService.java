package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.in.ApproveSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalResultNotificationPort;
import com.tablelink.backoffice.onboarding.application.port.out.RestaurantRegistrationPort;
import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationApprovalPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApproveSellerApplicationService implements ApproveSellerApplicationUseCase {

    private final SellerApplicationApprovalPort approvalPort;
    private final RestaurantRegistrationPort registrationPort;
    private final ApprovalResultNotificationPort notificationPort;

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public SellerApplicationDetail approve(Long id, Long userId) {
        SellerApplicationDetail approving = approvalPort.startApproval(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));

        try {
            registrationPort.register(approving);
        } catch (BusinessException exception) {
            approvalPort.failApproval(id);
            throw exception;
        }

        SellerApplicationDetail approved = approvalPort.completeApproval(id);
        notificationPort.notifyApprovalAfterCommit(userId, approved);
        return approved;
    }
}