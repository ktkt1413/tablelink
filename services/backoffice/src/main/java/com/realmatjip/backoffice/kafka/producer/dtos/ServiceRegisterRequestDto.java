package com.realmatjip.backoffice.kafka.producer.dtos;


import com.realmatjip.backoffice.kafka.producer.enums.ServiceType;
import com.realmatjip.backoffice.kafka.producer.enums.Status;

public record ServiceRegisterRequestDto(
        Long userId,
        ServiceType serviceType,
        Long serviceId,
        String userName,
        Status status

) {
}
