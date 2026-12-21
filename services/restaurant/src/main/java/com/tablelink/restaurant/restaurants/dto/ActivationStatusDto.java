package com.tablelink.restaurant.restaurants.dto;

import com.tablelink.restaurant.restaurants.entity.Restaurant;
import com.tablelink.restaurant.restaurants.enums.ActivationStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivationStatusDto {
    private Long id;
    private ActivationStatus isActivation;

    public static ActivationStatusDto from(Restaurant restaurant) {
        ActivationStatusDto dto = new ActivationStatusDto();
        dto.setId(restaurant.getId());
        dto.setIsActivation(restaurant.getIsActivation());
        return dto;
    }
}
