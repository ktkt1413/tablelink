package com.realmatjip.restaurant.restaurants.dto;


import com.realmatjip.restaurant.restaurants.enums.ActivationStatus;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ActivationRequestDto {
    private ActivationStatus status;
}
