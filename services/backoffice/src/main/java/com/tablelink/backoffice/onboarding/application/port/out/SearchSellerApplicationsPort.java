package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.query.PageQuery;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.PageResult;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface SearchSellerApplicationsPort {

    PageResult<SellerApplicationDetail> search(
            SearchSellerApplicationsQuery query,
            PageQuery pageQuery
    );
}