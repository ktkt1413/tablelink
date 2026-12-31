package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.in.RequestSellerApplicationApprovalUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalRequestNotificationPort;
import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationApprovalPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.domain.exception.InvalidApplicationStatusException;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplication;
import com.tablelink.backoffice.onboarding.domain.policy.SellerApplicationApprovalPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RequestSellerApplicationApprovalService
        implements RequestSellerApplicationApprovalUseCase {

    private final SellerApplicationApprovalPort approvalPort;
    private final ApprovalRequestNotificationPort notificationPort;

    @Override
    @Transactional
    public void requestApproval(Long id, Long userId) {

        SellerApplication application = approvalPort.loadActiveById(id)
                .orElseThrow(() ->
                        new BusinessException(ErrorCode.APPLICATION_NOT_FOUND)
                );

        SellerApplication requested = request(application);

        SellerApplicationDetail saved = approvalPort.save(requested);

        notificationPort.notifyAfterCommit(userId, saved);
    }

    private SellerApplication request(SellerApplication application) {
        try {
            return SellerApplicationApprovalPolicy.requestApproval(application);
        } catch (InvalidApplicationStatusException exception) {
            throw new BusinessException(
                    ErrorCode.INVALID_APPLICATION_STATUS,
                    exception.getMessage()
            );
        }
    }
}