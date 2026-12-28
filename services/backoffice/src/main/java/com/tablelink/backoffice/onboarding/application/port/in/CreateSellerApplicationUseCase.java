package com.tablelink.backoffice.onboarding.application.port.in;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.application.command.CreateSellerApplicationCommand;

public interface CreateSellerApplicationUseCase {
    SellerApplicationDetail create(CreateSellerApplicationCommand command);
}
