package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.onboarding.application.access.SellerAccess;
import com.tablelink.backoffice.onboarding.application.port.in.SearchSellerApplicationsUseCase;
import com.tablelink.backoffice.onboarding.application.port.out.SearchSellerApplicationsPort;
import com.tablelink.backoffice.onboarding.application.query.PageQuery;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.PageResult;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SearchSellerApplicationsService
        implements SearchSellerApplicationsUseCase {

    private final SearchSellerApplicationsPort searchPort;

    @Override
    @Transactional(readOnly = true)
    public PageResult<SellerApplicationDetail> search(
            SellerAccess access,
            SearchSellerApplicationsQuery query,
            PageQuery pageQuery
    ) {
        Long sellerId = access.forSearch(query.sellerId());

        return searchPort.search(
                query.withSellerId(sellerId),
                pageQuery
        );
    }
}