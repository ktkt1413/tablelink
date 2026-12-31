package com.tablelink.backoffice.onboarding.infrastructure.messaging.kafka;

import com.tablelink.backoffice.kafka.producer.KafkaMessagePublisher;
import com.tablelink.backoffice.kafka.producer.dtos.ServiceRegisterRequestDto;
import com.tablelink.backoffice.kafka.producer.enums.ServiceType;
import com.tablelink.backoffice.kafka.producer.enums.Status;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalResultNotificationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
@RequiredArgsConstructor
public class KafkaApprovalResultNotificationAdapter implements ApprovalResultNotificationPort {

    private static final String TOPIC = "restaurant";

    private final KafkaMessagePublisher publisher;

    @Override
    public void notifyApprovalAfterCommit(Long userId, SellerApplicationDetail application) {
        notifyAfterCommit(userId, application, Status.APPROVED);
    }

    @Override
    public void notifyRejectionAfterCommit(Long userId, SellerApplicationDetail application) {
        notifyAfterCommit(userId, application, Status.DECLINED);
    }

    private void notifyAfterCommit(Long userId, SellerApplicationDetail application, Status status) {
        ServiceRegisterRequestDto message = new ServiceRegisterRequestDto(
                userId,
                ServiceType.BACKOFFICE,
                null,
                application.owner(),
                status
        );

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publisher.sendRegisterResult(TOPIC, null, message);
                }
            });
        } else {
            publisher.sendRegisterResult(TOPIC, null, message);
        }
    }
}