package com.tablelink.backoffice.onboarding.application.port.out;

import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;

public interface RestaurantRegistrationPort {

    void register(SellerApplicationDetail application);
}