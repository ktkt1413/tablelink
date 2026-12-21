package com.tablelink.backoffice.client;

import com.tablelink.backoffice.client.dtos.RestaurantRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="real-matjip-restaurant")
public interface RestaurantClient {
    @PostMapping("/restaurants")
    void registerRestaurant(
            @RequestBody RestaurantRequestDto dto
    );
}
