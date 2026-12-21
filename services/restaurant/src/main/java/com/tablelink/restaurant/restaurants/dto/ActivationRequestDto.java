package com.tablelink.restaurant.restaurants.dto;


import com.tablelink.restaurant.restaurants.enums.ActivationStatus;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ActivationRequestDto {
    private ActivationStatus status;
}
