package com.tablelink.backoffice.user.service;

import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.common.security.AccessGuard;
import com.tablelink.backoffice.common.security.Action;
import com.tablelink.backoffice.common.security.ResourceScope;
import com.tablelink.backoffice.user.dto.Passport;
import com.tablelink.backoffice.user.enums.UserRole;
import com.tablelink.backoffice.user.exception.CommonExceptionType;
import com.tablelink.backoffice.user.exception.CustomRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceAccessChecker {

    private final SellerApplicationRepository sellerApplicationRepository;

    public void checkPermission(Passport passport, Action action, UserRole[] roles, Long objectId) {
        ResourceScope scope = null;
        if (objectId != null) {
            SellerApplication app = sellerApplicationRepository.findByIdAndDeletedAtIsNull(objectId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
            log.info("SellerApplication found: id={}, sellerId={}", app.getId(), app.getSellerId());

            // sellerId null이면 바로 예외 발생
            if (app.getSellerId() == null) {
                throw new BusinessException(ErrorCode.INVALID_INPUT, "해당 신청서의 판매자 아이디가 필요합니다.");
            }
            scope = ResourceScope.of(app.getSellerId());
            log.info("ResourceScope set with sellerId={}", app.getSellerId());
        }

        log.info("Checking roles: requiredRoles={}, userRole={}", Arrays.toString(roles), passport.role());
        // roles 필터링: 필요하면 AccessGuard 내부에서 검사
        if (roles.length != 0 && Arrays.stream(roles).noneMatch(r -> r == passport.role())) {
            throw new CustomRuntimeException(CommonExceptionType.REQUEST_ACCESS_DENIED);
        }
        log.info("Calling AccessGuard.requiredPermission - action={}, userId={}, role={}, scope={}",
                action, passport.userId(), passport.role(), scope);
        AccessGuard.requiredPermission(action, passport.userId(), passport.role(), Optional.ofNullable(scope));
    }
}
