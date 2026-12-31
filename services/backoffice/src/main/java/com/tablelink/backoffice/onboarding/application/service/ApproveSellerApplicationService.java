package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.in.ApproveSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalResultNotificationPort;
import com.tablelink.backoffice.onboarding.application.port.out.RestaurantRegistrationPort;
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
public class ApproveSellerApplicationService
        implements ApproveSellerApplicationUseCase {

    private final SellerApplicationApprovalPort approvalPort;
    private final RestaurantRegistrationPort registrationPort;
    private final ApprovalResultNotificationPort notificationPort;

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public SellerApplicationDetail approve(Long id, Long userId) {

        SellerApplication application = approvalPort.loadActiveById(id)
                .orElseThrow(() ->
                        new BusinessException(ErrorCode.APPLICATION_NOT_FOUND)
                );

        SellerApplication approving = startApproval(application);

        SellerApplicationDetail detail =
                approvalPort.saveAndFlush(approving);

        try {
            registrationPort.register(detail);
        } catch (BusinessException exception) {
            SellerApplication failed =
                    SellerApplicationApprovalPolicy.failApproval(approving);

            approvalPort.save(failed);

            throw exception;
        }

        SellerApplication approved =
                SellerApplicationApprovalPolicy.approve(approving);

        SellerApplicationDetail result = approvalPort.save(approved);

        notificationPort.notifyApprovalAfterCommit(userId, result);

        return result;
    }

    private SellerApplication startApproval(SellerApplication application) {
        try {
            return SellerApplicationApprovalPolicy.startApproval(application);
        } catch (InvalidApplicationStatusException exception) {
            throw new BusinessException(
                    ErrorCode.INVALID_APPLICATION_STATUS,
                    exception.getMessage()
            );
        }
    }
}