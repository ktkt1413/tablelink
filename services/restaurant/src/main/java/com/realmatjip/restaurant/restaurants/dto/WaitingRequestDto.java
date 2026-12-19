package com.realmatjip.restaurant.restaurants.dto;

import com.realmatjip.restaurant.restaurants.enums.WaitingStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WaitingRequestDto {
    private WaitingStatus status;
}
