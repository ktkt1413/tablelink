package com.realmatjip.restaurant.operatingDays.controller;


import com.realmatjip.restaurant.common.responses.ApiResponse;
import com.realmatjip.restaurant.operatingDays.dto.OperatingDaysResponseDto;
import com.realmatjip.restaurant.operatingDays.service.OperatingDaysService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/restaurantOpeningDates")
@Tag(name = "Operating Days", description = "음식점 운영일 조회 API")
public class OperatingDaysController {

    private final OperatingDaysService service;

    // 운영일 조회
    @Operation(summary = "음식점 운영일 조회", description = "음식점 ID로 운영일 목록을 조회합니다.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<List<OperatingDaysResponseDto>>> getOperatingDays(@PathVariable("id") Long id) {
        List<OperatingDaysResponseDto> dtoList = service.getOperatingDays(id);
        return ApiResponse.success(HttpStatus.OK, "조회 성공", dtoList);
    }
}
