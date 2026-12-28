package com.tablelink.backoffice.onboarding.application.port.in;

import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface UpdateSellerApplicationUseCase {
    SellerApplicationDetail update(UpdateSellerApplicationCommand command);
}