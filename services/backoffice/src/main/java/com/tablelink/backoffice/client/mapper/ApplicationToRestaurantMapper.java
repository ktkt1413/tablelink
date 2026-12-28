package com.tablelink.backoffice.client.mapper;

import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.client.dtos.RestaurantRequestDto;
import com.tablelink.backoffice.client.enums.restaurant.RestaurantType;

public class ApplicationToRestaurantMapper {
    public static RestaurantRequestDto toRestaurantRequestDto(SellerApplication sellerApplication) {
        return RestaurantRequestDto.builder()
                // 신청서에서 넘어온 값
                .applicationId(sellerApplication.getId())
                .name(sellerApplication.getBusinessName())
                .sellerId(sellerApplication.getSellerId())
                .address(sellerApplication.getAddress())
                .phoneNumber(sellerApplication.getContactNumber())
                .type(RestaurantType.KOREAN)
                .build();
    }
}
