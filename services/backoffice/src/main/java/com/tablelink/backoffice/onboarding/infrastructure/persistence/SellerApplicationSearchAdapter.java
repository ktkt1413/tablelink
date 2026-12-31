package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.port.out.SearchSellerApplicationsPort;
import com.tablelink.backoffice.onboarding.application.query.PageQuery;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.PageResult;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SellerApplicationSearchAdapter
        implements SearchSellerApplicationsPort {

    private final SellerApplicationRepository repository;

    @Override
    public PageResult<SellerApplicationDetail> search(
            SearchSellerApplicationsQuery query,
            PageQuery pageQuery
    ) {
        Pageable pageable = PageRequest.of(
                pageQuery.page(),
                pageQuery.size()
        );

        Page<SellerApplicationDetail> result = repository
                .searchApplication(query, pageable)
                .map(SellerApplicationDetailMapper::toDetail);

        return new PageResult<>(
                result.getContent(),
                result.getTotalElements()
        );
    }
}