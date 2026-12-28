package com.tablelink.backoffice.onboarding.application.port.in;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface RejectSellerApplicationUseCase {

    SellerApplicationDetail reject(Long id, Long userId);
}