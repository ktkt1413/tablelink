package com.realmatjip.restaurant.restaurants.controller;

import com.realmatjip.restaurant.common.responses.ApiResponse;
import com.realmatjip.restaurant.common.responses.PageResponse;
import com.realmatjip.restaurant.common.security.Action;
import com.realmatjip.restaurant.restaurants.dto.*;
import com.realmatjip.restaurant.restaurants.enums.RestaurantType;
import com.realmatjip.restaurant.restaurants.service.RestaurantService;
import com.realmatjip.restaurant.users.annotation.Authorize;
import com.realmatjip.restaurant.users.annotation.PassportHolder;
import com.realmatjip.restaurant.users.dto.Passport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequestMapping("/restaurants")
@RestController
@RequiredArgsConstructor
@Tag(name = "Restaurants", description = "음식점 조회, 생성, 수정, 삭제 API")
public class RestaurantController {

    private final RestaurantService restaurantService;

    // 음식점 이름, 지역명으로 검색, 비회원도 조회 가능
    @Operation(summary = "음식점 목록 조회", description = "음식점 이름, 지역, 유형 조건으로 음식점 목록을 조회합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<RestaurantListResponseDto>>> searchRestaurants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) RestaurantType type,
            Pageable pageable
    ) {
        PageResponse<RestaurantListResponseDto> response = restaurantService.searchRestaurants(name, city, type, pageable);
        return ApiResponse.success(HttpStatus.OK, "조회 성공", response);
    }

    // 단건 조회 , 비회원도 조회 가능
    @Operation(summary = "음식점 단건 조회", description = "음식점 ID로 음식점 상세 정보를 조회합니다.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RestaurantResponseDto>> getRestaurant(@PathVariable Long id) {
        RestaurantResponseDto dto = restaurantService.getRestaurant(id);
        return ApiResponse.success(HttpStatus.OK, "조회 성공", dto);
    }

    // 생성
    @Operation(summary = "음식점 생성", description = "판매자 음식점 정보를 생성합니다.")
    @SecurityRequirements({
            @SecurityRequirement(name = "X-User-Id"),
            @SecurityRequirement(name = "X-User-Role")
    })
    @PostMapping
    @Authorize(action = Action.CREATE)
    public ResponseEntity<ApiResponse<RestaurantResponseDto>> createRestaurant(
            @RequestBody RestaurantRequestDto requestDto,
            @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        RestaurantResponseDto dto = restaurantService.createRestaurant(requestDto);
        return ApiResponse.success(HttpStatus.CREATED, "음식점이 생성되었습니다.", dto);
    }

    // 수정
    @Operation(summary = "음식점 수정", description = "음식점 정보와 이미지 파일을 수정합니다.")
    @SecurityRequirements({
            @SecurityRequirement(name = "X-User-Id"),
            @SecurityRequirement(name = "X-User-Role")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Authorize(checkOwner = true, action = Action.UPDATE, resourceId = "id")
    public ResponseEntity<ApiResponse<RestaurantResponseDto>> updateRestaurant(
            @PathVariable Long id,
            @RequestPart("requestDto") RestaurantRequestDto requestDto,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        requestDto.setImageFile(imageFile);
        RestaurantResponseDto dto = restaurantService.updateRestaurant(id, requestDto);
        return ApiResponse.success(HttpStatus.OK, "해당 음식점이 수정되었습니다.", dto);
    }

    // 삭제
    @Operation(summary = "음식점 삭제", description = "음식점 ID로 음식점을 삭제 처리합니다.")
    @SecurityRequirements({
            @SecurityRequirement(name = "X-User-Id"),
            @SecurityRequirement(name = "X-User-Role")
    })
    @DeleteMapping("/{id}")
    @Authorize(action = Action.DELETE, resourceId = "id")
    public ResponseEntity<ApiResponse<Void>> deleteRestaurant(
            @PathVariable Long id,
            @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        restaurantService.deleteRestaurant(id);
        return ApiResponse.success(HttpStatus.NO_CONTENT, "해당 음식점이 삭제되었습니다.", null);
    }

    // 상태 변화 메서드

    @Operation(summary = "음식점 활성화 상태 변경", description = "음식점의 영업 활성 상태를 변경합니다.")
    @SecurityRequirements({
            @SecurityRequirement(name = "X-User-Id"),
            @SecurityRequirement(name = "X-User-Role")
    })
    @PostMapping("/{id}/activation")
    @Authorize(checkOwner = true, action = Action.UPDATE, resourceId = "id")
    public ResponseEntity<ApiResponse<ActivationStatusDto>> changeActivation(
            @PathVariable Long id,
            @RequestBody ActivationRequestDto dto,
            @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        ActivationStatusDto activationDto = restaurantService.changeActivation(id, dto);
        return ApiResponse.success(HttpStatus.OK, "음식점 활성화 상태가 변경되었습니다. ", activationDto);
    }

    @Operation(summary = "웨이팅 활성화 상태 변경", description = "음식점의 웨이팅 사용 상태를 변경합니다.")
    @SecurityRequirements({
            @SecurityRequirement(name = "X-User-Id"),
            @SecurityRequirement(name = "X-User-Role")
    })
    @PostMapping("/{id}/waiting")
    @Authorize(checkOwner = true, action = Action.UPDATE, resourceId = "id")
    public ResponseEntity<ApiResponse<WaitingStatusDto>> changeWaiting(
            @PathVariable Long id,
            @RequestBody WaitingRequestDto dto,
            @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        WaitingStatusDto waitingDto = restaurantService.changeWaiting(id, dto);
        return ApiResponse.success(HttpStatus.OK, "웨이팅 상태가 변경되었습니다. ", waitingDto);
    }

}
