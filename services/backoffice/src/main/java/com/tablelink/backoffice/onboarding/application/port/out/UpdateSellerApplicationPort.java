package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

import java.util.Optional;

public interface UpdateSellerApplicationPort {
    Optional<SellerApplicationDetail> updateActive(UpdateSellerApplicationCommand command);
}