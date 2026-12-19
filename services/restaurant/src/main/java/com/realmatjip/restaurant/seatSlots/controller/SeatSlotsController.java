package com.realmatjip.restaurant.seatSlots.controller;

import com.realmatjip.restaurant.common.responses.ApiResponse;
import com.realmatjip.restaurant.seatSlots.dtos.SeatSlotDto;
import com.realmatjip.restaurant.seatSlots.service.SeatSlotsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/seats")
@Tag(name = "Seat Slots", description = "좌석 조회 및 예약 API")
public class SeatSlotsController {

    private final SeatSlotsService service;

    //특정 레스토랑의 특정 날짜 예약 가능 좌석 조회
    @Operation(summary = "예약 가능 좌석 조회", description = "음식점과 운영일 기준으로 예약 가능 좌석을 조회합니다.")
    @GetMapping("/{restaurantId}/{operatingDayId}")
    public ResponseEntity<ApiResponse<List<SeatSlotDto>>> getSeats(
            @PathVariable Long restaurantId,
            @PathVariable Long operatingDayId
    ) {
        List<SeatSlotDto> slots = service.getSlots(restaurantId, operatingDayId);
        return ApiResponse.success(HttpStatus.OK, "좌석 조회 성공", slots);
    }

    // 좌석 예약

    @Operation(summary = "좌석 예약", description = "특정 좌석 슬롯에 예약 인원 수를 반영합니다.")
    @PostMapping("/{restaurantId}/{operatingDayId}/{slotId}/reserve")
    public ResponseEntity<ApiResponse<SeatSlotDto>> reserveSeat(
            @PathVariable Long restaurantId,
            @PathVariable Long operatingDayId,
            @PathVariable Long slotId,
            @RequestParam int count
    ) {
        SeatSlotDto dto = service.reserveSlot(restaurantId,operatingDayId, slotId, count);
        return ApiResponse.success(HttpStatus.OK, "예약 성공", dto);
    }

}
