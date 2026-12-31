package com.tablelink.backoffice.onboarding.infrastructure.client.restaurant;

import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.dtos.RestaurantRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="tablelink-restaurant")
public interface RestaurantClient {
    @PostMapping("/restaurants")
    void registerRestaurant(
            @RequestBody RestaurantRequestDto dto
    );
}
