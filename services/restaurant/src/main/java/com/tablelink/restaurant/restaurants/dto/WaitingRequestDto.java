package com.tablelink.restaurant.restaurants.dto;

import com.tablelink.restaurant.restaurants.enums.WaitingStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WaitingRequestDto {
    private WaitingStatus status;
}
