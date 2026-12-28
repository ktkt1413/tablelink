package com.tablelink.backoffice.onboarding.infrastructure.client;

import com.tablelink.backoffice.client.RestaurantClient;
import com.tablelink.backoffice.client.dtos.RestaurantRequestDto;
import com.tablelink.backoffice.client.enums.restaurant.RestaurantType;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.out.RestaurantRegistrationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FeignRestaurantRegistrationAdapter implements RestaurantRegistrationPort {

    private final RestaurantClient restaurantClient;

    @Override
    public void register(SellerApplicationDetail application) {
        try {
            RestaurantRequestDto request = RestaurantRequestDto.builder()
                    .applicationId(application.id())
                    .name(application.businessName())
                    .sellerId(application.sellerId())
                    .address(application.address())
                    .phoneNumber(application.contactNumber())
                    .type(RestaurantType.KOREAN)
                    .capacity(0)
                    .build();

            restaurantClient.registerRestaurant(request);
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.EXTERNAL_SERVICE_FAILURE, exception.getMessage());
        }
    }
}