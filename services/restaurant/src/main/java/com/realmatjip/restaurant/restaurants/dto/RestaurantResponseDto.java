package com.realmatjip.restaurant.restaurants.dto;

import com.realmatjip.restaurant.operatingDays.dto.OperatingDaysResponseDto;
import com.realmatjip.restaurant.restaurants.enums.ActivationStatus;
import com.realmatjip.restaurant.restaurants.enums.ClosedDays;
import com.realmatjip.restaurant.restaurants.enums.RestaurantType;
import com.realmatjip.restaurant.restaurants.enums.WaitingStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalTime;
import java.util.List;

@Data
public class RestaurantResponseDto {
    private Long id;
    private String name;
    private String imageUrl;
    private Long sellerId;
    private String address;
    private String phoneNumber;
    private ClosedDays closedDay;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime openTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime closeTime;

    private RestaurantType type;
    private Integer capacity;
    private ActivationStatus isActivation;
    private String city;
    private WaitingStatus waitingActivation;

    private List<OperatingDaysResponseDto> operatingDays;

}
