package com.tablelink.backoffice.onboarding.application.port.in;

import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SearchSellerApplicationsUseCase {
    Page<SellerApplicationDetail> search(SearchSellerApplicationsQuery query, Pageable pageable);
}