package com.tablelink.restaurant.kafka.producer;

import com.tablelink.restaurant.kafka.producer.dtos.ServiceRegisterRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaMessagePublisher {

    private final KafkaTemplate<String, ServiceRegisterRequestDto> kafkaTemplateSRR;

    // 음식점 등록 요청
    public void sendRegisterResult(String topic, String key, ServiceRegisterRequestDto dto) {
        kafkaTemplateSRR.send(topic, key, dto);
    }
}
