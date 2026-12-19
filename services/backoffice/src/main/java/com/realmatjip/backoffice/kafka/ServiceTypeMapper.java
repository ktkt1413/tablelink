package com.realmatjip.backoffice.kafka;

import com.realmatjip.backoffice.common.enums.BusinessType;
import com.realmatjip.backoffice.kafka.producer.enums.ServiceType;

public class ServiceTypeMapper {
    public static ServiceType fromBusinessType(BusinessType businessType) {
        return switch (businessType){
            case EXHIBITION -> ServiceType.EXHIBITION;
            case RESTAURANT ->  ServiceType.RESTAURANT;
            case PERFORMANCE ->  ServiceType.PERFORMANCE;
        };
    }
}
