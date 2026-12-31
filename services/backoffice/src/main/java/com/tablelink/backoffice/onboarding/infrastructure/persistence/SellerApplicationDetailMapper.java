package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;

final class SellerApplicationDetailMapper {

    private SellerApplicationDetailMapper() {
    }

    static SellerApplicationDetail toDetail(SellerApplicationJpaEntity application) {
        return new SellerApplicationDetail(
                application.getId(),
                application.getSellerId(),
                application.getRegistrationNumber(),
                application.getBusinessName(),
                application.getOwner(),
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