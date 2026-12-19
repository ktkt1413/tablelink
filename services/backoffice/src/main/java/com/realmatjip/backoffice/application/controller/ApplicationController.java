package com.realmatjip.backoffice.application.controller;


import com.realmatjip.backoffice.application.dtos.ApplicationRequestDto;
import com.realmatjip.backoffice.application.dtos.ApplicationResponseDto;
import com.realmatjip.backoffice.application.dtos.ApplicationSearchDto;
import com.realmatjip.backoffice.application.service.ApplicationService;
import com.realmatjip.backoffice.common.response.ApiResponse;
import com.realmatjip.backoffice.common.security.Action;
import com.realmatjip.backoffice.user.annotation.Authorize;
import com.realmatjip.backoffice.user.annotation.PassportHolder;
import com.realmatjip.backoffice.user.dto.Passport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RequestMapping("backOffice/application")
@RestController
@Tag(name = "Applications", description = "입점 신청서 조회, 생성, 승인, 거절 API")
@SecurityRequirements({
        @SecurityRequirement(name = "X-User-Id"),
        @SecurityRequirement(name = "X-User-Role")
})
public class ApplicationController {

    private final ApplicationService service;

    // 단건 조회
    @Operation(summary = "입점 신청서 단건 조회", description = "신청서 ID로 입점 신청서 상세 정보를 조회합니다.")
    @Authorize( checkOwner = true, action = Action.READ, resourceId = "id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationResponseDto>> getApplication(@PathVariable("id") Long id,
                                                                              @Parameter(hidden = true) @PassportHolder Passport passport) {
        ApplicationResponseDto dto = service.getApplication(id);
        return ApiResponse.success(HttpStatus.OK, "신청서 조회 성공", dto);
    }

    // 조건 기반 검색(목록)
    @Operation(summary = "입점 신청서 목록 조회", description = "조건과 페이징 정보로 입점 신청서 목록을 조회합니다.")
    @Authorize(checkOwner = true, action = Action.READ)
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ApplicationResponseDto>>> searchApplication(@RequestBody ApplicationSearchDto searchDto,
                                                                                         @Parameter(hidden = true) @PassportHolder Passport passport,
                                                                                         Pageable pageable) {
        Page<ApplicationResponseDto> pageDto = service.getApplications(searchDto, pageable);
        return ApiResponse.success(HttpStatus.OK, "신청서 조회 성공", pageDto);
    }

    // 신청서 생성
    @Operation(summary = "입점 신청서 생성", description = "판매자 입점 신청서를 생성합니다.")
    @Authorize(checkOwner = false, action = Action.CREATE)
    @PostMapping
    public ResponseEntity<ApiResponse<ApplicationResponseDto>> createApplication(@Valid @RequestBody ApplicationRequestDto dto,
                                                                                   @Parameter(hidden = true) @PassportHolder Passport passport) {
        ApplicationResponseDto responseDto = service.createApplication(dto, passport.userId());
        return ApiResponse.success(HttpStatus.OK, "신청서 생성 성공", responseDto);
    }

    // 신청서 수정
    @Operation(summary = "입점 신청서 수정", description = "신청서 ID로 입점 신청서 내용을 수정합니다.")
    @Authorize(checkOwner = true, action = Action.UPDATE, resourceId = "id")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationResponseDto>> updateApplication(@PathVariable Long id,
                                                                                   @Valid @RequestBody ApplicationRequestDto dto,
                                                                                   @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        ApplicationResponseDto responseDto = service.updateApplication(id, dto);
        return ApiResponse.success(HttpStatus.OK, "신청서 수정 성공", responseDto);
    }

    // 신청서 삭제
    @Operation(summary = "입점 신청서 삭제", description = "신청서 ID로 입점 신청서를 삭제 처리합니다.")
    @Authorize(checkOwner = true, action = Action.DELETE, resourceId = "id")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationResponseDto>> deleteApplication(@PathVariable Long id,
                                                                                   @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        service.deleteApplication(id);
        return ApiResponse.success(HttpStatus.OK, "신청서 삭제 성공", null);
    }

    // 신청서 승인 요청
    @Operation(summary = "입점 신청서 승인 요청", description = "작성된 신청서를 승인 요청 상태로 전환합니다.")
    @Authorize(checkOwner = true, action = Action.UPDATE, resourceId = "id")
    @PostMapping("/{id}/register")
    public ResponseEntity<ApiResponse<Void>> requestApproval(@PathVariable Long id,
                                                               @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        service.requestApproval(id, passport.userId());
        return ApiResponse.success(HttpStatus.OK, "신청 완료", null);
    }

    // 신청서 승인
    @Operation(summary = "입점 신청서 승인", description = "관리자가 입점 신청서를 승인합니다.")
    @Authorize(action = Action.APPROVE, resourceId = "id")
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<ApplicationResponseDto>> approve(@PathVariable Long id,
                                                                         @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        ApplicationResponseDto dto = service.approveApplication(id, passport.userId(), passport.role());
        return ApiResponse.success(HttpStatus.OK, "승인 완료", dto);
    }

    // 신청서 거절
    @Operation(summary = "입점 신청서 거절", description = "관리자가 입점 신청서를 거절합니다.")
    @Authorize(action = Action.REJECT, resourceId = "id")
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<ApplicationResponseDto>> reject(@PathVariable Long id,
                                                                        @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        ApplicationResponseDto dto = service.rejectApplication(id, passport.userId());
        return ApiResponse.success(HttpStatus.OK, "거절 완료", dto);
    }
}
