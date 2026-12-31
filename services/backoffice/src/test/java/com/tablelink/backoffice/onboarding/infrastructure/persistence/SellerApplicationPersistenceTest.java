package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplication;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.mapper.SellerApplicationMapper;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.repository.SellerApplicationRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SellerApplicationPersistenceTest {

    private final LocalDateTime createdAt =
            LocalDateTime.of(2025, 1, 1, 12, 0);

    // 검증 대상 — 사업자 정보 수정 시 소유자와 신청 상태는 유지한다.
    @Test
    void updatesBusinessInfoWithoutChangingOwnershipOrStatus() {

        // Given — 10번 판매자의 대기 중인 신청서가 존재한다.
        var repository = mock(SellerApplicationRepository.class);

        var adapter = new SellerApplicationUpdateAdapter(repository);

        var entity = givenApplication();

        when(repository.findByIdAndDeletedAtIsNull(42L))
                .thenReturn(Optional.of(entity));

        when(repository.save(entity)).thenReturn(entity);

        var command = new UpdateSellerApplicationCommand(
                42L,
                1234567890L,
                "새 식당",
                "김대표",
                "서울",
                "02-123-4567",
                "new@example.com"
        );

        // When — 신청서 정보를 수정한다.
        var result = adapter.updateActive(command).orElseThrow();

        // Then — 저장이 요청됐는지 확인한다.
        verify(repository).save(entity);

        // 변경되어야 하는 정보 검증
        assertEquals(
                command.registrationNumber(),
                result.registrationNumber()
        );

        assertEquals(command.businessName(), result.businessName());
        assertEquals(command.owner(), result.owner());
        assertEquals(command.address(), result.address());
        assertEquals(command.contactNumber(), result.contactNumber());
        assertEquals(command.email(), result.email());
        assertNotNull(result.updatedAt());

        // 변경되면 안 되는 정보 검증
        assertEquals(42L, result.id());
        assertEquals(10L, result.sellerId());
        assertEquals("PENDING", result.status());
        assertEquals(createdAt, result.createdAt());
        assertNull(entity.getDeletedAt());
    }

    // 검증 대상 — Domain에서 결정한 상태와 수정 시각을 반영한다.
    @Test
    void appliesDomainStatusWithoutChangingBusinessInfo() {

        // Given — Domain에서 승인 요청 상태를 결정했다.
        var entity = givenApplication();

        var domain = new SellerApplication(
                42L,
                SellerApplicationStatus.APPROVAL_REQUESTED
        );

        // When — Domain 상태를 JPA Entity에 반영한다.
        SellerApplicationMapper.applyStatus(domain, entity);

        // Then — 상태와 수정 시각이 변경된다.
        assertEquals(domain.status(), entity.getStatus());
        assertNotNull(entity.getUpdatedAt());

        // 기존 신청서 정보는 유지된다.
        assertEquals("기존 식당", entity.getBusinessName());
        assertEquals(10L, entity.getSellerId());
        assertEquals(createdAt, entity.getCreatedAt());
    }

    private SellerApplicationJpaEntity givenApplication() {
        return SellerApplicationJpaEntity.builder()
                .id(42L)
                .sellerId(10L)
                .businessName("기존 식당")
                .status(SellerApplicationStatus.PENDING)
                .createdAt(createdAt)
                .build();
    }
}