package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.common.enums.SellerApplicationStatus;
import com.tablelink.backoffice.onboarding.application.port.out.RequestSellerApplicationApprovalPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SellerApplicationApprovalRequestAdapter
        implements RequestSellerApplicationApprovalPort {

    private final SellerApplicationRepository repository;

    @Override
    public Optional<SellerApplicationDetail> markActiveApplicationAsApprovalRequested(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .map(application -> {
                    application.setStatus(SellerApplicationStatus.APPROVAL_REQUESTED);
                    return SellerApplicationDetailMapper.toDetail(repository.save(application));
                });
    }
}