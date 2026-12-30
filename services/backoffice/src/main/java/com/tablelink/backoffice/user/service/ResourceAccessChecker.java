package com.tablelink.backoffice.user.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.common.security.AccessGuard;
import com.tablelink.backoffice.common.security.Action;
import com.tablelink.backoffice.common.security.SellerOwnershipScope;
import com.tablelink.backoffice.user.dto.Passport;
import com.tablelink.backoffice.user.enums.UserRole;
import com.tablelink.backoffice.user.exception.CommonExceptionType;
import com.tablelink.backoffice.user.exception.CustomRuntimeException;
import com.tablelink.backoffice.user.port.out.LoadApplicationOwnerPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ResourceAccessChecker {

    private final LoadApplicationOwnerPort ownerPort;

    public void checkPermission(Passport passport, Action action, UserRole[] roles, Long objectId) {
        Optional<SellerOwnershipScope> scope = loadScope(objectId);

        if (roles.length != 0 && Arrays.stream(roles).noneMatch(role -> role == passport.role())) {
            throw new CustomRuntimeException(CommonExceptionType.REQUEST_ACCESS_DENIED);
        }

        AccessGuard.requiredPermission(action, passport.userId(), passport.role(), scope);
    }

    private Optional<SellerOwnershipScope> loadScope(Long objectId) {
        if (objectId == null) {
            return Optional.empty();
        }

        LoadApplicationOwnerPort.ApplicationOwner owner = ownerPort.findActiveApplicationOwner(objectId)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));

        if (owner.sellerId() == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "해당 신청서의 판매자 아이디가 필요합니다.");
        }

        return Optional.of(SellerOwnershipScope.of(owner.sellerId()));
    }
}