package com.tablelink.backoffice.onboarding.application;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.out.LoadSellerApplicationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetSellerApplicationService implements GetSellerApplicationUseCase {

    private final LoadSellerApplicationPort loadSellerApplicationPort;

    @Override
    @Transactional(readOnly = true)
    public SellerApplicationDetail getById(Long id) {
        return loadSellerApplicationPort.findActiveById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
    }
}