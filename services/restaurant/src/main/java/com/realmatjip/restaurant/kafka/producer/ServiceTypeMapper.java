package com.realmatjip.restaurant.kafka.producer;

import com.realmatjip.restaurant.kafka.producer.enums.BusinessType;
import com.realmatjip.restaurant.kafka.producer.enums.ServiceType;

import static com.realmatjip.restaurant.kafka.producer.enums.ServiceType.*;

public class ServiceTypeMapper {
    public static ServiceType fromBusinessType(BusinessType businessType) {
        return switch (businessType){
            case EXHIBITION -> EXHIBITION;
            case RESTAURANT ->  RESTAURANT;
            case PERFORMANCE ->  PERFORMANCE;
        };
    }
}

