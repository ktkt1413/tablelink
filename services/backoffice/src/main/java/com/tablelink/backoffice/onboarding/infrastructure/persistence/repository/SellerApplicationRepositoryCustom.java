package com.tablelink.backoffice.onboarding.infrastructure.persistence.repository;

import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SellerApplicationRepositoryCustom {

    Page<SellerApplicationJpaEntity> searchApplication(
            SearchSellerApplicationsQuery query,
            Pageable pageable
    );
}