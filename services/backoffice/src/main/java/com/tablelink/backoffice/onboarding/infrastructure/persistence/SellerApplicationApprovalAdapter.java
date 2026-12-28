package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.common.enums.BusinessType;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationApprovalPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SellerApplicationApprovalAdapter implements SellerApplicationApprovalPort {

    private final SellerApplicationRepository repository;

    @Override
    public Optional<SellerApplicationDetail> startApproval(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .map(application -> {
                    if (application.getBusinessType() != BusinessType.RESTAURANT) {
                        throw new BusinessException(
                                ErrorCode.INVALID_APPLICATION_STATUS,
                                "음식점 신청서만 승인할 수 있습니다."
                        );
                    }

                    application.startApproval();
                    repository.saveAndFlush(application);
                    return SellerApplicationDetailMapper.toDetail(application);
                });
    }

    @Override
    public SellerApplicationDetail completeApproval(Long id) {
        SellerApplication application = findActiveApplication(id);
        application.approve();
        repository.save(application);
        return SellerApplicationDetailMapper.toDetail(application);
    }

    @Override
    public void failApproval(Long id) {
        SellerApplication application = findActiveApplication(id);
        application.failApproval();
        repository.save(application);
    }

    private SellerApplication findActiveApplication(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
    }
}