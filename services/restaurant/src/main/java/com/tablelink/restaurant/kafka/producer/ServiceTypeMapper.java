package com.tablelink.restaurant.kafka.producer;

import com.tablelink.restaurant.kafka.producer.enums.BusinessType;
import com.tablelink.restaurant.kafka.producer.enums.ServiceType;

import static com.tablelink.restaurant.kafka.producer.enums.ServiceType.*;

public class ServiceTypeMapper {
    public static ServiceType fromBusinessType(BusinessType businessType) {
        return switch (businessType){
            case EXHIBITION -> EXHIBITION;
            case RESTAURANT ->  RESTAURANT;
            case PERFORMANCE ->  PERFORMANCE;
        };
    }
}

