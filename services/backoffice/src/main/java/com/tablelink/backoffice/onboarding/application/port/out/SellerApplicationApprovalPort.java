package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

import java.util.Optional;

public interface SellerApplicationApprovalPort {

    Optional<SellerApplicationDetail> startApproval(Long id);

    SellerApplicationDetail completeApproval(Long id);

    void failApproval(Long id);
}