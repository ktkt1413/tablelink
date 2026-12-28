package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.port.in.UpdateSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.UpdateSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateSellerApplicationService implements UpdateSellerApplicationUseCase {

    private final UpdateSellerApplicationPort updatePort;

    @Override
    @Transactional
    public SellerApplicationDetail update(UpdateSellerApplicationCommand command) {
        return updatePort.updateActive(command)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
    }
}