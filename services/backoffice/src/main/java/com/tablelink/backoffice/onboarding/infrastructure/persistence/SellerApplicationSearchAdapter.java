package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.port.out.SearchSellerApplicationsPort;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SellerApplicationSearchAdapter implements SearchSellerApplicationsPort {

    private final SellerApplicationRepository repository;

    @Override
    public Page<SellerApplicationDetail> search(
            SearchSellerApplicationsQuery query, Pageable pageable
    ) {
        return repository.searchApplication(query, pageable)
                .map(SellerApplicationDetailMapper::toDetail);
    }
}