package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplication;

import java.util.Optional;

public interface SellerApplicationApprovalPort {

    Optional<SellerApplication> loadActiveById(Long id);

    SellerApplicationDetail save(SellerApplication application);

    SellerApplicationDetail saveAndFlush(SellerApplication application);
}