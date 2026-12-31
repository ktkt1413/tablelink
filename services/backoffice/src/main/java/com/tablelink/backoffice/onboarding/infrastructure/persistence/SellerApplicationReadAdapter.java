package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.application.port.out.LoadSellerApplicationPort;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SellerApplicationReadAdapter implements LoadSellerApplicationPort {

    private final SellerApplicationRepository repository;

    @Override
    public Optional<SellerApplicationDetail> findActiveById(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .map(SellerApplicationDetailMapper::toDetail);
    }
}