package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.port.out.UpdateSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SellerApplicationUpdateAdapter
        implements UpdateSellerApplicationPort {

    private final SellerApplicationRepository repository;

    @Override
    public Optional<SellerApplicationDetail> updateActive(
            UpdateSellerApplicationCommand command
    ) {
        return repository.findByIdAndDeletedAtIsNull(command.id())
                .map(entity -> {
                    entity.updateBusinessInfo(
                            command.registrationNumber(),
                            command.businessName(),
                            command.owner(),
                            command.address(),
                            command.contactNumber(),
                            command.email(),
                            LocalDateTime.now()
                    );

                    return SellerApplicationDetailMapper.toDetail(
                            repository.save(entity)
                    );
                });
    }
}