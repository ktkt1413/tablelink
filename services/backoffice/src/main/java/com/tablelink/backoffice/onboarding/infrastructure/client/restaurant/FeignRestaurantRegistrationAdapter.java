package com.tablelink.backoffice.onboarding.infrastructure.client.restaurant;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.onboarding.application.port.out.RestaurantRegistrationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.dtos.RestaurantRequestDto;
import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.enums.RestaurantType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FeignRestaurantRegistrationAdapter implements RestaurantRegistrationPort {

    private final RestaurantClient restaurantClient;

    @Override
    public void register(SellerApplicationDetail application) {
        RestaurantRequestDto request = toRequest(application);

        try {
            restaurantClient.registerRestaurant(request);
        } catch (Exception exception) {
            throw new BusinessException(
                    ErrorCode.EXTERNAL_SERVICE_FAILURE,
                    exception.getMessage()
            );
        }
    }

    private RestaurantRequestDto toRequest(SellerApplicationDetail application) {
        return RestaurantRequestDto.builder()
                .applicationId(application.id())
                .name(application.businessName())
                .sellerId(application.sellerId())
                .address(application.address())
                .phoneNumber(application.contactNumber())
                .type(RestaurantType.KOREAN)
                .capacity(0)
                .build();
    }
}