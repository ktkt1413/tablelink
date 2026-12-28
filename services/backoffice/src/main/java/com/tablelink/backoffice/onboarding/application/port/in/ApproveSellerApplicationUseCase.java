package com.tablelink.backoffice.onboarding.application.port.in;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface ApproveSellerApplicationUseCase {

    SellerApplicationDetail approve(Long id, Long userId);
}