package com.tablelink.backoffice.kafka;

import com.tablelink.backoffice.common.enums.BusinessType;
import com.tablelink.backoffice.kafka.producer.enums.ServiceType;

public class ServiceTypeMapper {
    public static ServiceType fromBusinessType(BusinessType businessType) {
        return switch (businessType){
            case EXHIBITION -> ServiceType.EXHIBITION;
            case RESTAURANT ->  ServiceType.RESTAURANT;
            case PERFORMANCE ->  ServiceType.PERFORMANCE;
        };
    }
}
