package com.realmatjip.restaurant.restaurants.dto;

import com.realmatjip.restaurant.restaurants.entity.Restaurant;
import com.realmatjip.restaurant.restaurants.enums.ActivationStatus;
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
