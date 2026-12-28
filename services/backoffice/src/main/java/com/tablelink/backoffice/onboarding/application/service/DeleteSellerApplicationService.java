package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.in.DeleteSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.DeleteSellerApplicationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteSellerApplicationService implements DeleteSellerApplicationUseCase {

    private final DeleteSellerApplicationPort deletePort;

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!deletePort.deleteActiveById(id)) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
    }
}
