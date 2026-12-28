package com.tablelink.backoffice.onboarding.repository;

import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SellerApplicationRepositoryCustom {

    Page<SellerApplication> searchApplication(
            SearchSellerApplicationsQuery query,
            Pageable pageable
    );
}