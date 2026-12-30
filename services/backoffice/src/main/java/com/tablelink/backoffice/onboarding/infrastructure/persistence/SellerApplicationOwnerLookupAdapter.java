package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import com.tablelink.backoffice.user.port.out.LoadApplicationOwnerPort;
import com.tablelink.backoffice.user.port.out.LoadApplicationOwnerPort.ApplicationOwner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SellerApplicationOwnerLookupAdapter implements LoadApplicationOwnerPort {

    private final SellerApplicationRepository repository;

    @Override
    public Optional<ApplicationOwner> findActiveApplicationOwner(Long applicationId) {
        return repository.findByIdAndDeletedAtIsNull(applicationId)
                .map(application -> new ApplicationOwner(application.getSellerId()));
    }
}