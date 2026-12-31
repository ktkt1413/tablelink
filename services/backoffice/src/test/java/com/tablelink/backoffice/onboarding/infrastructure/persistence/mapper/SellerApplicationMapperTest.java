package com.tablelink.backoffice.onboarding.infrastructure.persistence.mapper;

import com.tablelink.backoffice.onboarding.domain.model.SellerApplication;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SellerApplicationMapperTest {

    // 검증 대상 — JPA 엔티티를 순수 도메인 객체로 변환한다.
    @Test
    void convertsEntityToDomain() {

        // Given — 승인 요청 상태의 신청서 엔티티
        SellerApplicationJpaEntity entity = SellerApplicationJpaEntity.builder()
                .id(42L)
                .status(SellerApplicationStatus.APPROVAL_REQUESTED)
                .build();

        // When — 도메인 객체로 변환한다.
        SellerApplication domain = SellerApplicationMapper.toDomain(entity);

        // Then — 식별자와 상태가 동일하다.
        assertEquals(42L, domain.id());
        assertEquals(SellerApplicationStatus.APPROVAL_REQUESTED, domain.status());
    }

    // 검증 대상 — 상태 변경 시 기존 신청서의 다른 정보가 유지된다.
    @Test
    void appliesStatusWithoutChangingApplicationDetails() {

        // Given — 기존 신청서와 승인 완료 도메인 객체
        SellerApplicationJpaEntity entity = SellerApplicationJpaEntity.builder()
                .id(42L)
                .businessName("테스트 식당")
                .owner("대표자")
                .status(SellerApplicationStatus.APPROVING)
                .build();

        SellerApplication domain = new SellerApplication(
                42L,
                SellerApplicationStatus.APPROVED
        );

        // When — 도메인의 상태를 엔티티에 반영한다.
        SellerApplicationMapper.applyStatus(domain, entity);

        // Then — 상태와 수정 시간이 반영되고 기존 신청서 정보는 유지된다.
        assertEquals(SellerApplicationStatus.APPROVED, entity.getStatus());
        assertNotNull(entity.getUpdatedAt());
        assertEquals("테스트 식당", entity.getBusinessName());
        assertEquals("대표자", entity.getOwner());
    }
}