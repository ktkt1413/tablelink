package com.tablelink.backoffice.user.service;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.common.security.Action;
import com.tablelink.backoffice.user.dto.Passport;
import com.tablelink.backoffice.user.enums.UserRole;
import com.tablelink.backoffice.user.exception.CustomRuntimeException;
import com.tablelink.backoffice.user.port.out.LoadApplicationOwnerPort;
import com.tablelink.backoffice.user.port.out.LoadApplicationOwnerPort.ApplicationOwner;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ResourceAccessCheckerTest {

    private final LoadApplicationOwnerPort ownerPort = mock(LoadApplicationOwnerPort.class);
    private final ResourceAccessChecker checker = new ResourceAccessChecker(ownerPort);

    // 검증 대상 — 판매자가 자신의 신청서를 읽을 수 있다.
    @Test
    void allowsSellerToReadOwnApplication() {
        // Given — 42번 신청서의 소유자는 10번 판매자다.
        Passport seller = new Passport(10L, UserRole.SELLER);
        when(ownerPort.findActiveApplicationOwner(42L))
                .thenReturn(Optional.of(new ApplicationOwner(10L)));

        // When / Then — 같은 판매자의 조회 요청은 예외 없이 통과한다.
        assertDoesNotThrow(() ->
                checker.checkPermission(seller, Action.READ, new UserRole[0], 42L));
        verify(ownerPort).findActiveApplicationOwner(42L);
    }

    // 검증 대상 — 판매자가 다른 판매자의 신청서를 읽을 수 없다.
    @Test
    void deniesSellerWhoDoesNotOwnApplication() {
        // Given — 42번 신청서의 소유자는 20번이고 요청자는 10번이다.
        Passport seller = new Passport(10L, UserRole.SELLER);
        when(ownerPort.findActiveApplicationOwner(42L))
                .thenReturn(Optional.of(new ApplicationOwner(20L)));

        // When — 10번 판매자가 조회 권한 검사를 요청한다.
        BusinessException exception = assertThrows(BusinessException.class, () ->
                checker.checkPermission(seller, Action.READ, new UserRole[0], 42L));

        // Then — 소유권 불일치로 접근이 거부된다.
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    // 검증 대상 — 활성 신청서가 없으면 신청서 없음 오류가 발생한다.
    @Test
    void failsWhenActiveApplicationDoesNotExist() {
        // Given — 42번 활성 신청서가 없다.
        Passport seller = new Passport(10L, UserRole.SELLER);
        when(ownerPort.findActiveApplicationOwner(42L)).thenReturn(Optional.empty());

        // When — 42번 신청서의 조회 권한을 검사한다.
        BusinessException exception = assertThrows(BusinessException.class, () ->
                checker.checkPermission(seller, Action.READ, new UserRole[0], 42L));

        // Then — 신청서 없음 오류를 반환한다.
        assertEquals(ErrorCode.APPLICATION_NOT_FOUND, exception.getErrorCode());
    }

    // 검증 대상 — 신청서가 있어도 판매자 ID가 비어 있으면 입력 오류가 발생한다.
    @Test
    void failsWhenApplicationHasNoSellerId() {
        // Given — 42번 신청서는 존재하지만 판매자 ID가 없다.
        Passport seller = new Passport(10L, UserRole.SELLER);
        when(ownerPort.findActiveApplicationOwner(42L))
                .thenReturn(Optional.of(new ApplicationOwner(null)));

        // When — 42번 신청서의 조회 권한을 검사한다.
        BusinessException exception = assertThrows(BusinessException.class, () ->
                checker.checkPermission(seller, Action.READ, new UserRole[0], 42L));

        // Then — 신청서 없음과 구분되는 입력 오류를 반환한다.
        assertEquals(ErrorCode.INVALID_INPUT, exception.getErrorCode());
    }

    // 검증 대상 — 신규 생성에는 기존 신청서 소유자 조회가 필요하지 않다.
    @Test
    void skipsOwnerLookupForCreation() {
        // Given — 판매자가 신청서 ID 없이 신규 생성을 요청한다.
        Passport seller = new Passport(10L, UserRole.SELLER);

        // When / Then — 생성 권한을 허용하고 소유자 조회 포트를 호출하지 않는다.
        assertDoesNotThrow(() ->
                checker.checkPermission(seller, Action.CREATE, new UserRole[0], null));
        verifyNoInteractions(ownerPort);
    }

    // 검증 대상 — 소유자라도 엔드포인트의 허용 역할에 없으면 접근이 거부된다.
    @Test
    void deniesOwnerWhenRoleIsNotAllowed() {
        // Given — 신청서 소유자는 SELLER이고 엔드포인트는 MASTER만 허용한다.
        Passport seller = new Passport(10L, UserRole.SELLER);
        when(ownerPort.findActiveApplicationOwner(42L))
                .thenReturn(Optional.of(new ApplicationOwner(10L)));

        // When / Then — 소유자라도 역할 제한에 걸린다.
        assertThrows(CustomRuntimeException.class, () ->
                checker.checkPermission(seller, Action.READ, new UserRole[]{UserRole.MASTER}, 42L));
        verify(ownerPort).findActiveApplicationOwner(42L);
    }
}