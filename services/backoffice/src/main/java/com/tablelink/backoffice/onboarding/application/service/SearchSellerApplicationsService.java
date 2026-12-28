package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.onboarding.application.port.in.SearchSellerApplicationsUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.SearchSellerApplicationsPort;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SearchSellerApplicationsService implements SearchSellerApplicationsUseCase {

    private final SearchSellerApplicationsPort searchPort;

    @Override
    @Transactional(readOnly = true)
    public Page<SellerApplicationDetail> search(
            SearchSellerApplicationsQuery query, Pageable pageable
    ) {
        return searchPort.search(query, pageable);
    }
}