package com.tablelink.backoffice.onboarding.infrastructure.messaging.kafka;

import com.tablelink.backoffice.kafka.producer.KafkaMessagePublisher;
import com.tablelink.backoffice.kafka.producer.dtos.BackofficeRegisterDto;
import com.tablelink.backoffice.kafka.producer.enums.ServiceType;
import com.tablelink.backoffice.onboarding.application.port.out.ApprovalRequestNotificationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
@RequiredArgsConstructor
public class KafkaApprovalRequestNotificationAdapter
        implements ApprovalRequestNotificationPort {

    private static final String TOPIC = "register";

    private final KafkaMessagePublisher publisher;

    @Override
    public void notifyAfterCommit(Long userId, SellerApplicationDetail application) {
        BackofficeRegisterDto message = new BackofficeRegisterDto(
                userId,
                ServiceType.BACKOFFICE,
                null,
                ServiceType.RESTAURANT,
                application.businessName(),
                application.owner()
        );

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publisher.sendBackOfficeRegister(TOPIC, null, message);
                }
            });
        } else {
            publisher.sendBackOfficeRegister(TOPIC, null, message);
        }
    }
}