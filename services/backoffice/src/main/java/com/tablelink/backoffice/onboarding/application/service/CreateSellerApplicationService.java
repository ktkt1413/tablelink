package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.onboarding.application.command.CreateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.port.in.CreateSellerApplicationUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.CreateSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.port.out.CreateSellerApplicationPort.NewApplication;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CreateSellerApplicationService implements CreateSellerApplicationUseCase {

    private final CreateSellerApplicationPort createSellerApplicationPort;

    @Override
    @Transactional
    public SellerApplicationDetail create(CreateSellerApplicationCommand command) {
        Long sellerId = command.sellerId() != null
                ? command.sellerId()
                : command.userId();

        return createSellerApplicationPort.insert(new NewApplication(
                sellerId,
                command.registrationNumber(),
                command.businessName(),
                command.owner(),
                command.address(),
                command.contactNumber(),
                command.email(),
                LocalDateTime.now()
        ));
    }
}