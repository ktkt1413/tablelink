package com.tablelink.backoffice.onboarding.application.port.in;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface GetSellerApplicationUseCase {
    SellerApplicationDetail getById(Long id);
}
