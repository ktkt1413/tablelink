package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.out.SellerApplicationApprovalPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplication;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.mapper.SellerApplicationMapper;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SellerApplicationApprovalAdapter
        implements SellerApplicationApprovalPort {

    private final SellerApplicationRepository repository;

    @Override
    public Optional<SellerApplication> loadActiveById(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .map(SellerApplicationMapper::toDomain);
    }

    @Override
    public SellerApplicationDetail save(SellerApplication application) {
        SellerApplicationJpaEntity entity = findActiveApplication(application.id());

        SellerApplicationMapper.applyStatus(application, entity);
        repository.save(entity);

        return SellerApplicationDetailMapper.toDetail(entity);
    }

    @Override
    public SellerApplicationDetail saveAndFlush(SellerApplication application) {
        SellerApplicationJpaEntity entity = findActiveApplication(application.id());

        SellerApplicationMapper.applyStatus(application, entity);
        repository.saveAndFlush(entity);

        return SellerApplicationDetailMapper.toDetail(entity);
    }

    private SellerApplicationJpaEntity findActiveApplication(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() ->
                        new BusinessException(ErrorCode.APPLICATION_NOT_FOUND)
                );
    }
}