package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.RestaurantClient;
import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.dtos.RestaurantRequestDto;
import com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.kafka.producer.KafkaMessagePublisher;
import com.tablelink.backoffice.kafka.producer.dtos.ServiceRegisterRequestDto;
import com.tablelink.backoffice.kafka.producer.enums.ServiceType;
import com.tablelink.backoffice.kafka.producer.enums.Status;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;
import com.tablelink.backoffice.onboarding.infrastructure.client.restaurant.FeignRestaurantRegistrationAdapter;
import com.tablelink.backoffice.onboarding.infrastructure.messaging.kafka.KafkaApprovalResultNotificationAdapter;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.SellerApplicationApprovalAdapter;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.repository.SellerApplicationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ApproveSellerApplicationFlowTest {

    private final SellerApplicationRepository repository =
            mock(SellerApplicationRepository.class);
    private final RestaurantClient restaurantClient = mock(RestaurantClient.class);
    private final KafkaMessagePublisher publisher = mock(KafkaMessagePublisher.class);

    private final ApproveSellerApplicationService service =
            new ApproveSellerApplicationService(
                    new SellerApplicationApprovalAdapter(repository),
                    new FeignRestaurantRegistrationAdapter(restaurantClient),
                    new KafkaApprovalResultNotificationAdapter(publisher)
            );

    @BeforeEach
    void startSynchronization() {
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach
    void clearSynchronization() {
        TransactionSynchronizationManager.clearSynchronization();
    }

    // 검증 대상 — 승인 처리 상태를 먼저 반영하고, 커밋 콜백에서 승인 결과를 발행한다.
    @Test
    void approvesAndPublishesAfterCommit() {
        // Given — 42번 음식점 신청서가 승인 요청 상태다.
        SellerApplicationJpaEntity application = givenApplication(SellerApplicationStatus.APPROVAL_REQUESTED);
        expectApprovingWhenFlushed(application);

        // When — 10번 관리자가 승인한다.
        SellerApplicationDetail result = service.approve(42L, 10L);

        // Then — 플러시, 외부 등록, 완료 저장 순서로 실행된다.
        InOrder order = inOrder(repository, restaurantClient);
        order.verify(repository).saveAndFlush(application);
        order.verify(restaurantClient).registerRestaurant(any(RestaurantRequestDto.class));
        order.verify(repository).save(application);
        assertEquals(SellerApplicationStatus.APPROVED, application.getStatus());
        assertEquals("APPROVED", result.status());
        assertEquals(1, TransactionSynchronizationManager.getSynchronizations().size());
        verifyNoInteractions(publisher);

        // When — 등록된 커밋 성공 콜백을 실행한다.
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(TransactionSynchronization::afterCommit);

        // Then — 음식점 토픽에 승인 결과를 한 번 발행한다.
        ServiceRegisterRequestDto expected = new ServiceRegisterRequestDto(
                10L, ServiceType.BACKOFFICE, null, "대표자", Status.APPROVED
        );
        verify(publisher).sendRegisterResult("restaurant", null, expected);
    }

    // 검증 대상 — 외부 등록이 실패하면 실패 상태를 저장하고 승인 알림을 예약하지 않는다.
    @Test
    void savesFailedStatusWhenRestaurantRegistrationFails() {
        // Given — 승인 요청 상태이며 Feign 호출이 실패한다.
        SellerApplicationJpaEntity application = givenApplication(SellerApplicationStatus.APPROVAL_REQUESTED);
        expectApprovingWhenFlushed(application);

        doAnswer(invocation -> {
            assertEquals(SellerApplicationStatus.APPROVING, application.getStatus());
            throw new IllegalStateException("음식점 서비스 호출 실패");
        }).when(restaurantClient).registerRestaurant(any(RestaurantRequestDto.class));

        doAnswer(invocation -> {
            SellerApplicationJpaEntity saved = invocation.getArgument(0);
            assertEquals(SellerApplicationStatus.APPROVAL_FAILED, saved.getStatus());
            return saved;
        }).when(repository).save(application);

        // When — 승인 중 외부 등록 예외가 발생한다.
        BusinessException exception = assertThrows(
                BusinessException.class, () -> service.approve(42L, 10L)
        );

        // Then — 실패 상태를 저장한 뒤 외부 서비스 오류를 전달하고 알림 예약을 생략한다.
        assertEquals(ErrorCode.EXTERNAL_SERVICE_FAILURE, exception.getErrorCode());
        assertEquals(SellerApplicationStatus.APPROVAL_FAILED, application.getStatus());
        InOrder order = inOrder(repository, restaurantClient);
        order.verify(repository).saveAndFlush(application);
        order.verify(restaurantClient).registerRestaurant(any(RestaurantRequestDto.class));
        order.verify(repository).save(application);
        assertTrue(TransactionSynchronizationManager.getSynchronizations().isEmpty());
        verifyNoInteractions(publisher);
    }

    // 검증 대상 — 아직 승인 요청되지 않은 신청서는 외부 서비스에 등록하지 않는다.
    @Test
    void rejectsInvalidStateBeforeCallingRestaurantService() {
        // Given — 신청서가 PENDING 상태다.
        SellerApplicationJpaEntity application = givenApplication(SellerApplicationStatus.PENDING);

        // When — 승인 처리를 시도한다.
        BusinessException exception = assertThrows(
                BusinessException.class, () -> service.approve(42L, 10L)
        );

        // Then — 상태가 유지되고 저장, 외부 호출, 알림 예약이 발생하지 않는다.
        assertEquals(ErrorCode.INVALID_APPLICATION_STATUS, exception.getErrorCode());
        assertEquals(SellerApplicationStatus.PENDING, application.getStatus());
        verify(repository, never()).saveAndFlush(any(SellerApplicationJpaEntity.class));
        verify(repository, never()).save(any(SellerApplicationJpaEntity.class));
        assertTrue(TransactionSynchronizationManager.getSynchronizations().isEmpty());
        verifyNoInteractions(restaurantClient, publisher);
    }

    private SellerApplicationJpaEntity givenApplication(SellerApplicationStatus status) {
        SellerApplicationJpaEntity application = SellerApplicationJpaEntity.builder()
                .id(42L)
                .sellerId(20L)
                .businessName("테스트 식당")
                .owner("대표자")
                .address("서울")
                .contactNumber("02-123-4567")
                .status(status)
                .build();
        when(repository.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.of(application));
        return application;
    }

    private void expectApprovingWhenFlushed(SellerApplicationJpaEntity application) {
        doAnswer(invocation -> {
            SellerApplicationJpaEntity flushed = invocation.getArgument(0);
            assertEquals(SellerApplicationStatus.APPROVING, flushed.getStatus());
            return flushed;
        }).when(repository).saveAndFlush(application);
    }
}