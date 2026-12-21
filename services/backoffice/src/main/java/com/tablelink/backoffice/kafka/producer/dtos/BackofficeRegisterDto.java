package com.tablelink.backoffice.kafka.producer.dtos;

import com.tablelink.backoffice.kafka.producer.enums.ServiceType;

public record BackofficeRegisterDto(
        Long userId,
        ServiceType serviceType,
        Long serviceId,
        ServiceType requestServiceType,
        String requestServiceName,
        String requestUserName
) {
}
