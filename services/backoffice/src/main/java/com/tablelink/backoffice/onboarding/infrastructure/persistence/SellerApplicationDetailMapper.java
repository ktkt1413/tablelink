package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;

final class SellerApplicationDetailMapper {

    private SellerApplicationDetailMapper() {
    }

    static SellerApplicationDetail toDetail(SellerApplication application) {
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