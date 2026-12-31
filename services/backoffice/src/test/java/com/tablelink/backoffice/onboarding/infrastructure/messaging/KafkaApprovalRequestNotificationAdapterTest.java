package com.tablelink.backoffice.onboarding.infrastructure.messaging;

import com.tablelink.backoffice.kafka.producer.KafkaMessagePublisher;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.infrastructure.messaging.kafka.KafkaApprovalRequestNotificationAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class KafkaApprovalRequestNotificationAdapterTest {

    // 검증 대상 — 알림 등록 시점에는 발행하지 않고, 커밋 콜백에서 register 토픽에 발행한다.
    @Test
    void publishesFromAfterCommitCallback() {
        // Given — 트랜잭션 동기화가 활성화되어 있고 저장 결과가 준비되어 있다.
        KafkaMessagePublisher publisher = mock(KafkaMessagePublisher.class);
        KafkaApprovalRequestNotificationAdapter adapter =
                new KafkaApprovalRequestNotificationAdapter(publisher);
        SellerApplicationDetail application = new SellerApplicationDetail(
                42L, 20L, null, "테스트 식당", "대표자",
                null, null, null, "APPROVAL_REQUESTED", null, null
        );
        TransactionSynchronizationManager.initSynchronization();

        try {
            // When — 알림을 예약한다.
            adapter.notifyAfterCommit(10L, application);

            // Then — 예약만 한 시점에는 Kafka를 호출하지 않는다.
            verifyNoInteractions(publisher);

            // When — 등록된 커밋 콜백을 실행한다.
            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(TransactionSynchronization::afterCommit);

            // Then — Kafka 발행을 한 번 요청한다.
            verify(publisher).sendBackOfficeRegister(eq("register"), isNull(), any());
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}