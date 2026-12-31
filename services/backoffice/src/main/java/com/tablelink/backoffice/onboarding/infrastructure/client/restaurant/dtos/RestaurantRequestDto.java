package com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.dtos;

import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.enums.ActivationStatus;
import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.enums.ClosedDays;
import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.enums.RestaurantType;
import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.enums.WaitingStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RestaurantRequestDto {

    private Long applicationId;
    private String name;
    private Long sellerId;
    private String address;
    private String phoneNumber;
    private ClosedDays closedDay;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime openTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime closeTime;

    private RestaurantType type;
    private int capacity;
    private ActivationStatus isActivation;
    private String city;
    private WaitingStatus waitingActivation;
}
