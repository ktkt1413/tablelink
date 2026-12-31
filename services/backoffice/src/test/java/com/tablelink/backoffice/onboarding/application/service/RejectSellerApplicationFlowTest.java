package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.onboarding.domain.model.SellerApplicationStatus;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.kafka.producer.KafkaMessagePublisher;
import com.tablelink.backoffice.kafka.producer.dtos.ServiceRegisterRequestDto;
import com.tablelink.backoffice.kafka.producer.enums.ServiceType;
import com.tablelink.backoffice.kafka.producer.enums.Status;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;
import com.tablelink.backoffice.onboarding.infrastructure.messaging.kafka.KafkaApprovalResultNotificationAdapter;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.SellerApplicationApprovalAdapter;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.repository.SellerApplicationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RejectSellerApplicationFlowTest {

    private final SellerApplicationRepository repository =
            mock(SellerApplicationRepository.class);
    private final KafkaMessagePublisher publisher =
            mock(KafkaMessagePublisher.class);

    private final RejectSellerApplicationService service =
            new RejectSellerApplicationService(
                    new SellerApplicationApprovalAdapter(repository),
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

    // 검증 대상 — 승인 요청 상태를 거절 상태로 저장하고 커밋 콜백에서 결과를 발행한다.
    @Test
    void rejectsAndPublishesAfterCommit() {
        // Given — 42번 음식점 신청서가 승인 요청 상태다.
        SellerApplicationJpaEntity application = givenApplication(SellerApplicationStatus.APPROVAL_REQUESTED);

        // When — 10번 사용자가 신청서를 거절한다.
        SellerApplicationDetail result = service.reject(42L, 10L);

        // Then — 상태와 수정 시간이 반영되고, Kafka 발행은 아직 실행되지 않는다.
        assertEquals(SellerApplicationStatus.REJECTED, application.getStatus());
        assertNotNull(application.getUpdatedAt());
        assertEquals("REJECTED", result.status());
        verify(repository).save(application);
        verifyNoInteractions(publisher);

        // When — 등록된 커밋 성공 콜백을 실행한다.
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(TransactionSynchronization::afterCommit);

        // Then — 음식점 토픽에 기존 형식의 거절 결과를 한 번 발행한다.
        ServiceRegisterRequestDto expected = new ServiceRegisterRequestDto(
                10L, ServiceType.BACKOFFICE, null, "대표자", Status.DECLINED
        );
        verify(publisher).sendRegisterResult("restaurant", null, expected);
    }

    // 검증 대상 — 승인 요청 전의 신청서는 거절할 수 없다.
    @Test
    void rejectsInvalidStateWithoutSavingOrSchedulingNotification() {
        // Given — 신청서가 아직 PENDING 상태다.
        SellerApplicationJpaEntity application = givenApplication(SellerApplicationStatus.PENDING);

        // When — 해당 신청서의 거절을 시도한다.
        BusinessException exception = assertThrows(
                BusinessException.class, () -> service.reject(42L, 10L)
        );

        // Then — 상태는 그대로이며 저장과 알림 예약이 발생하지 않는다.
        assertEquals(ErrorCode.INVALID_APPLICATION_STATUS, exception.getErrorCode());
        assertEquals(SellerApplicationStatus.PENDING, application.getStatus());
        verify(repository, never()).save(any(SellerApplicationJpaEntity.class));
        assertTrue(TransactionSynchronizationManager.getSynchronizations().isEmpty());
        verifyNoInteractions(publisher);
    }

    // 검증 대상 — 활성 신청서가 없으면 거절 결과를 예약하지 않는다.
    @Test
    void failsWhenActiveApplicationDoesNotExist() {
        // Given — 42번 활성 신청서를 찾을 수 없다.
        when(repository.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.empty());

        // When — 해당 신청서의 거절을 시도한다.
        BusinessException exception = assertThrows(
                BusinessException.class, () -> service.reject(42L, 10L)
        );

        // Then — 신청서 없음 오류가 발생하고 저장과 알림 예약은 실행되지 않는다.
        assertEquals(ErrorCode.APPLICATION_NOT_FOUND, exception.getErrorCode());
        verify(repository, never()).save(any(SellerApplicationJpaEntity.class));
        assertTrue(TransactionSynchronizationManager.getSynchronizations().isEmpty());
        verifyNoInteractions(publisher);
    }

    // 검증 대상 — 롤백 완료 콜백에서는 Kafka를 호출하지 않는다.
    @Test
    void doesNotPublishOnRollback() {
        // Given — 승인 요청 상태의 신청서를 거절해서 콜백이 등록됐다.
        givenApplication(SellerApplicationStatus.APPROVAL_REQUESTED);
        service.reject(42L, 10L);
        assertEquals(1, TransactionSynchronizationManager.getSynchronizations().size());

        // When — 등록된 콜백에 롤백 완료를 전달한다.
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(callback ->
                        callback.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK)
                );

        // Then — Kafka 발행기가 호출되지 않는다.
        verifyNoInteractions(publisher);
    }

    private SellerApplicationJpaEntity givenApplication(SellerApplicationStatus status) {
        SellerApplicationJpaEntity application = SellerApplicationJpaEntity.builder()
                .id(42L)
                .owner("대표자")
                .status(status)
                .build();
        when(repository.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.of(application));
        return application;
    }
}