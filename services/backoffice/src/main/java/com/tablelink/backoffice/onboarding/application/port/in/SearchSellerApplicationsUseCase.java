package com.tablelink.backoffice.onboarding.application.port.in;

import com.tablelink.backoffice.onboarding.application.access.SellerAccess;
import com.tablelink.backoffice.onboarding.application.query.PageQuery;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.PageResult;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface SearchSellerApplicationsUseCase {

    PageResult<SellerApplicationDetail> search(
            SellerAccess access,
            SearchSellerApplicationsQuery query,
            PageQuery pageQuery
    );
}