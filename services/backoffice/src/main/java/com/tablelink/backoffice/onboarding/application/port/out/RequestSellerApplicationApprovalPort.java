package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

import java.util.Optional;

public interface RequestSellerApplicationApprovalPort {
    Optional<SellerApplicationDetail> markActiveApplicationAsApprovalRequested(Long id);
}
