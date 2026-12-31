package com.tablelink.backoffice.onboarding.presentation.controller;

import com.tablelink.backoffice.onboarding.application.access.SellerAccess;

import com.tablelink.backoffice.onboarding.application.query.PageQuery;
import com.tablelink.backoffice.onboarding.application.result.PageResult;
import org.springframework.data.domain.PageImpl;
import com.tablelink.backoffice.onboarding.application.port.in.*;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.presentation.dtos.SellerApplicationRequestDto;
import com.tablelink.backoffice.onboarding.presentation.dtos.SellerApplicationResponseDto;
import com.tablelink.backoffice.onboarding.presentation.dtos.SellerApplicationSearchDto;
import com.tablelink.backoffice.common.response.ApiResponse;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.common.security.Action;
import com.tablelink.backoffice.user.annotation.Authorize;
import com.tablelink.backoffice.user.annotation.PassportHolder;
import com.tablelink.backoffice.user.dto.Passport;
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
public class OnboardingController {

    private final GetSellerApplicationUseCase getSellerApplicationUseCase;
    private final CreateSellerApplicationUseCase createSellerApplicationUseCase;
    private final DeleteSellerApplicationUseCase deleteSellerApplicationUseCase;
    private final UpdateSellerApplicationUseCase updateSellerApplicationUseCase;
    private final SearchSellerApplicationsUseCase searchSellerApplicationsUseCase;
    private final RequestSellerApplicationApprovalUseCase requestSellerApplicationApprovalUseCase;
    private final RejectSellerApplicationUseCase rejectSellerApplicationUseCase;
    private final ApproveSellerApplicationUseCase approveSellerApplicationUseCase;

    // 단건 조회
    @Operation(summary = "입점 신청서 단건 조회", description = "신청서 ID로 입점 신청서 상세 정보를 조회합니다.")
    @Authorize(action = Action.READ, resourceId = "id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SellerApplicationResponseDto>> getApplication(@PathVariable("id") Long id,
                                                                                    @Parameter(hidden = true) @PassportHolder Passport passport) {
        SellerApplicationDetail detail = getSellerApplicationUseCase.getById(id);
        SellerApplicationResponseDto dto = SellerApplicationResponseDto.fromDetail(detail);
        return ApiResponse.success(HttpStatus.OK, "신청서 조회 성공", dto);
    }

    // 조건 기반 검색(목록)
    @Operation(summary = "입점 신청서 목록 조회", description = "조건과 페이징 정보로 입점 신청서 목록을 조회합니다.")
    @Authorize(action = Action.LIST)
    @GetMapping
    public ResponseEntity<ApiResponse<Page<SellerApplicationResponseDto>>> searchApplication(
            @RequestBody SellerApplicationSearchDto searchDto,
            @Parameter(hidden = true) @PassportHolder Passport passport,
            Pageable pageable
    ) {
        PageQuery pageQuery = new PageQuery(
                pageable.getPageNumber(),
                pageable.getPageSize()
        );

        PageResult<SellerApplicationDetail> result =
                searchSellerApplicationsUseCase.search(
                        sellerAccess(passport), searchDto.toQuery(),
                        pageQuery
                );

        Page<SellerApplicationResponseDto> response = new PageImpl<>(
                result.content().stream()
                        .map(SellerApplicationResponseDto::fromDetail)
                        .toList(),
                pageable,
                result.totalElements()
        );

        return ApiResponse.success(
                HttpStatus.OK,
                "신청서 조회 성공",
                response
        );
    }

    // 신청서 생성
    @Operation(summary = "입점 신청서 생성", description = "판매자 입점 신청서를 생성합니다.")
    @Authorize(action = Action.CREATE)
    @PostMapping
    public ResponseEntity<ApiResponse<SellerApplicationResponseDto>> createApplication(@Valid @RequestBody SellerApplicationRequestDto dto,
                                                                                       @Parameter(hidden = true) @PassportHolder Passport passport) {
        SellerApplicationDetail detail =
                createSellerApplicationUseCase.create(dto.toCommand(sellerAccess(passport)));

        return ApiResponse.success(
                HttpStatus.OK,
                "신청서 생성 성공",
                SellerApplicationResponseDto.fromDetail(detail)
        );
    }

    // 신청서 수정
    @Operation(summary = "입점 신청서 수정", description = "신청서 ID로 입점 신청서 내용을 수정합니다.")
    @Authorize(action = Action.UPDATE, resourceId = "id")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SellerApplicationResponseDto>> updateApplication(@PathVariable Long id,
                                                                                       @Valid @RequestBody SellerApplicationRequestDto dto,
                                                                                       @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        SellerApplicationDetail detail =
                updateSellerApplicationUseCase.update(dto.toUpdateCommand(id));
        return ApiResponse.success(HttpStatus.OK,
                "신청서 수정 성공",
                SellerApplicationResponseDto.fromDetail(detail));
    }
    // 신청서 삭제
    @Operation(summary = "입점 신청서 삭제", description = "신청서 ID로 입점 신청서를 삭제 처리합니다.")
    @Authorize(action = Action.DELETE, resourceId = "id")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<SellerApplicationResponseDto>> deleteApplication(@PathVariable Long id,
                                                                                       @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        deleteSellerApplicationUseCase.deleteById(id);
        return ApiResponse.success(HttpStatus.OK, "신청서 삭제 성공", null);
    }

    // 신청서 승인 요청
    @Operation(summary = "입점 신청서 승인 요청", description = "작성된 신청서를 승인 요청 상태로 전환합니다.")
    @Authorize(action = Action.UPDATE, resourceId = "id")
    @PostMapping("/{id}/register")
    public ResponseEntity<ApiResponse<Void>> requestApproval(
            @PathVariable Long id,
            @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        requestSellerApplicationApprovalUseCase.requestApproval(id, passport.userId());
        return ApiResponse.success(HttpStatus.OK, "신청 완료", null);
    }

    @Operation(summary = "입점 신청서 승인", description = "관리자가 입점 신청서를 승인합니다.")
    @Authorize(action = Action.APPROVE, resourceId = "id")
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<SellerApplicationResponseDto>> approve(
            @PathVariable Long id,
            @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        SellerApplicationDetail approved =
                approveSellerApplicationUseCase.approve(id, passport.userId());

        return ApiResponse.success(
                HttpStatus.OK,
                "승인 완료",
                SellerApplicationResponseDto.fromDetail(approved)
        );
    }

    // 신청서 거절
    @Operation(summary = "입점 신청서 거절", description = "관리자가 입점 신청서를 거절합니다.")
    @Authorize(action = Action.REJECT, resourceId = "id")
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<SellerApplicationResponseDto>> reject(
            @PathVariable Long id,
            @Parameter(hidden = true) @PassportHolder Passport passport
    ) {
        SellerApplicationDetail rejected =
                rejectSellerApplicationUseCase.reject(id, passport.userId());

        return ApiResponse.success(
                HttpStatus.OK,
                "거절 완료",
                SellerApplicationResponseDto.fromDetail(rejected)
        );
    }

    private SellerAccess sellerAccess(Passport passport) {
        return switch (passport.role()) {
            case MASTER -> new SellerAccess(passport.userId(), SellerAccess.Role.MASTER);
            case SELLER -> new SellerAccess(passport.userId(), SellerAccess.Role.SELLER);
            case NORMAL -> throw new BusinessException(ErrorCode.ACCESS_DENIED);
        };
    }
}
