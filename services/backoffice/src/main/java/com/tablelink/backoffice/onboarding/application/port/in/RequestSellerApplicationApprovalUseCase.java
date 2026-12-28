package com.tablelink.backoffice.onboarding.application.port.in;

public interface RequestSellerApplicationApprovalUseCase {
    void requestApproval(Long id, Long userId);
}
