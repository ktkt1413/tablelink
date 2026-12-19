package com.realmatjip.backoffice.kafka.producer;

import com.realmatjip.backoffice.kafka.producer.dtos.BackofficeRegisterDto;
import com.realmatjip.backoffice.kafka.producer.dtos.ServiceRegisterRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Kafka Producer", description = "Kafka 메시지 발행 테스트 API")
public class ProducerController {

    private final ProducerService producerService;

    @Operation(summary = "서비스 등록 결과 메시지 발행", description = "지정한 Kafka topic/key로 서비스 등록 결과 메시지를 발행합니다.")
    @PostMapping("/send-register/topic")
    public String sendRegisterMessage(@RequestParam("topic") String topic,
                                   @RequestParam("key") String key,
                                   @RequestBody ServiceRegisterRequestDto dto) {
        producerService.sendRegisterResult(topic, key, dto);
        return "ServiceRegisterRequestDto message sent to Kafka topic: " + topic;
    }


    @Operation(summary = "백오피스 등록 메시지 발행", description = "지정한 Kafka topic/key로 백오피스 등록 메시지를 발행합니다.")
    @PostMapping("/send-backoffice")
    public String sendBackofficeMessage(@RequestParam("topic") String topic,
                                   @RequestParam("key") String key,
                                   @RequestBody BackofficeRegisterDto dto) {
        producerService.sendBackOfficeRegister(topic, key, dto);
        return "BackofficeRegisterDto message sent to Kafka topic: " + topic;
    }

}
