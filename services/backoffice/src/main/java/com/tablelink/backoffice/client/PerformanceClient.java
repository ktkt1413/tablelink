package com.tablelink.backoffice.client;

import com.tablelink.backoffice.client.dtos.CreatePerformanceRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "performance-service")
public interface PerformanceClient {

    @PostMapping("/performances")
    void registerPerformance(
            @RequestBody CreatePerformanceRequestDto dto
    );
}
