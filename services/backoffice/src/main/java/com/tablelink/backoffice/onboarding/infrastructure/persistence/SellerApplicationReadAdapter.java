package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.application.port.out.LoadSellerApplicationPort;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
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
                .map(this::toDetail);
    }

    private SellerApplicationDetail toDetail(SellerApplication application) {
        return new SellerApplicationDetail(
                application.getId(),
                application.getSellerId(),
                application.getRegistrationNumber(),
                application.getBusinessName(),
                application.getOwner(),
                enumName(application.getBusinessType()),
                application.getAddress(),
                application.getContactNumber(),
                application.getEmail(),
                enumName(application.getStatus()),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }

    private static String enumName(Enum<?> value) {
        return value == null ? null : value.name();
    }
}