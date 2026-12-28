package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.port.out.UpdateSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SellerApplicationUpdateAdapter implements UpdateSellerApplicationPort {

    private final SellerApplicationRepository repository;

    @Override
    public Optional<SellerApplicationDetail> updateActive(
            UpdateSellerApplicationCommand command
    ) {
        return repository.findByIdAndDeletedAtIsNull(command.id())
                .map(entity -> {
                    entity.setRegistrationNumber(command.registrationNumber());
                    entity.setBusinessName(command.businessName());
                    entity.setOwner(command.owner());
                    entity.setAddress(command.address());
                    entity.setContactNumber(command.contactNumber());
                    entity.setEmail(command.email());
                    entity.setUpdatedAt(LocalDateTime.now());

                    return SellerApplicationDetailMapper.toDetail(repository.save(entity));
                });
    }
}