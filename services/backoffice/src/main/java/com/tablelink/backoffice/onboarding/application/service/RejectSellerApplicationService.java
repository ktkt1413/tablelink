package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.in.RejectSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalResultNotificationPort;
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
public class RejectSellerApplicationService
        implements RejectSellerApplicationUseCase {

    private final SellerApplicationApprovalPort approvalPort;
    private final ApprovalResultNotificationPort notificationPort;

    @Override
    @Transactional
    public SellerApplicationDetail reject(Long id, Long userId) {

        SellerApplication application = approvalPort.loadActiveById(id)
                .orElseThrow(() ->
                        new BusinessException(ErrorCode.APPLICATION_NOT_FOUND)
                );

        SellerApplication rejected = rejectApplication(application);

        SellerApplicationDetail result = approvalPort.save(rejected);

        notificationPort.notifyRejectionAfterCommit(userId, result);

        return result;
    }

    private SellerApplication rejectApplication(SellerApplication application) {
        try {
            return SellerApplicationApprovalPolicy.reject(application);
        } catch (InvalidApplicationStatusException exception) {
            throw new BusinessException(
                    ErrorCode.INVALID_APPLICATION_STATUS,
                    exception.getMessage()
            );
        }
    }
}