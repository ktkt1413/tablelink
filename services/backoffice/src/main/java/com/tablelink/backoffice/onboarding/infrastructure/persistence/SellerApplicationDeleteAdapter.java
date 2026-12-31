package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.port.out.DeleteSellerApplicationPort;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SellerApplicationDeleteAdapter implements DeleteSellerApplicationPort {

    private final SellerApplicationRepository repository;

    @Override
    public boolean deleteActiveById(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .map(application -> {
                    repository.delete(application);
                    return true;
                })
                .orElse(false);
    }
}