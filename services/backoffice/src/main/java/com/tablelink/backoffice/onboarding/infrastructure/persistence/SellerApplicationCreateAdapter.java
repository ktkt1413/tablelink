package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.common.enums.BusinessType;
import com.tablelink.backoffice.common.enums.SellerApplicationStatus;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.application.port.out.CreateSellerApplicationPort;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SellerApplicationCreateAdapter implements CreateSellerApplicationPort {

    private final SellerApplicationRepository repository;

    @Override
    public SellerApplicationDetail insert(NewApplication application) {
        SellerApplication entity = SellerApplication.builder()
                .sellerId(application.sellerId())
                .registrationNumber(application.registrationNumber())
                .businessName(application.businessName())
                .owner(application.owner())
                .address(application.address())
                .contactNumber(application.contactNumber())
                .email(application.email())
                .businessType(BusinessType.RESTAURANT)
                .status(SellerApplicationStatus.PENDING)
                .createdAt(application.createdAt())
                .build();

        return SellerApplicationDetailMapper.toDetail(repository.save(entity));
    }
}