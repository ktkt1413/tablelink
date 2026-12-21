package com.tablelink.backoffice.client;

import com.tablelink.backoffice.client.dtos.ExhibitionCreateRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="exhibition-service")
public interface ExhibitionClient {
    @PostMapping("/internal/exhibitions")
    void registerExhibition(
            @RequestBody ExhibitionCreateRequestDto dto
    );
}
