package com.tablelink.backoffice.onboarding.infrastructure.persistence.mapper;

import com.tablelink.backoffice.onboarding.domain.model.SellerApplication;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;

import java.time.LocalDateTime;

public final class SellerApplicationMapper {

    private SellerApplicationMapper() {
    }

    public static SellerApplication toDomain(
            SellerApplicationJpaEntity entity
    ) {
        return new SellerApplication(
                entity.getId(),
                entity.getStatus()
        );
    }

    public static void applyStatus(
            SellerApplication domain,
            SellerApplicationJpaEntity entity
    ) {
        entity.applyStatus(
                domain.status(),
                LocalDateTime.now()
        );
    }
}