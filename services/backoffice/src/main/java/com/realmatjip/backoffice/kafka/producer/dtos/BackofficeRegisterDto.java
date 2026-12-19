package com.realmatjip.backoffice.kafka.producer.dtos;

import com.realmatjip.backoffice.kafka.producer.enums.ServiceType;

public record BackofficeRegisterDto(
        Long userId,
        ServiceType serviceType,
        Long serviceId,
        ServiceType requestServiceType,
        String requestServiceName,
        String requestUserName
) {
}
