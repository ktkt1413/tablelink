package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.in.RejectSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalResultNotificationPort;
import com.tablelink.backoffice.onboarding.application.port.out.RejectSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RejectSellerApplicationService implements RejectSellerApplicationUseCase {

    private final RejectSellerApplicationPort rejectPort;
    private final ApprovalResultNotificationPort notificationPort;

    @Override
    @Transactional
    public SellerApplicationDetail reject(Long id, Long userId) {
        SellerApplicationDetail rejected = rejectPort.rejectActiveById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));

        notificationPort.notifyRejectionAfterCommit(userId, rejected);
        return rejected;
    }
}