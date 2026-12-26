package com.tablelink.backoffice.onboarding.service;

import com.tablelink.backoffice.onboarding.dtos.SellerApplicationRequestDto;
import com.tablelink.backoffice.onboarding.dtos.SellerApplicationResponseDto;
import com.tablelink.backoffice.onboarding.dtos.SellerApplicationSearchDto;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import com.tablelink.backoffice.client.mapper.ApplicationToExhibitionMapper;
import com.tablelink.backoffice.client.mapper.ApplicationToPerformanceMapper;
import com.tablelink.backoffice.client.mapper.ApplicationToRestaurantMapper;
import com.tablelink.backoffice.client.ExhibitionClient;
import com.tablelink.backoffice.client.PerformanceClient;
import com.tablelink.backoffice.client.RestaurantClient;
import com.tablelink.backoffice.common.enums.SellerApplicationStatus;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.tablelink.backoffice.kafka.ServiceTypeMapper;
import com.tablelink.backoffice.kafka.producer.KafkaMessagePublisher;
import com.tablelink.backoffice.kafka.producer.dtos.BackofficeRegisterDto;
import com.tablelink.backoffice.kafka.producer.dtos.ServiceRegisterRequestDto;
import com.tablelink.backoffice.kafka.producer.enums.ServiceType;
import com.tablelink.backoffice.kafka.producer.enums.Status;
import com.tablelink.backoffice.user.enums.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;


@Service
@RequiredArgsConstructor
public class OnboardingService {
    private final SellerApplicationRepository sellerApplicationRepository;
    private final ExhibitionClient exhibitionClient;
    private final RestaurantClient restaurantClient;
    private final PerformanceClient performanceClient;
    private final KafkaMessagePublisher kafkaMessagePublisher;  // 카프카 프로듀서

    // 목록 조회 사업장명, 사업주명, 사업 종류, 기간 검색
    @Transactional
    public Page<SellerApplicationResponseDto> getApplications(SellerApplicationSearchDto searchDto, Pageable pageable) {

        return sellerApplicationRepository.searchApplication(searchDto, pageable);
    }

    // 신청서 생성
    @Transactional
    public SellerApplicationResponseDto createApplication(SellerApplicationRequestDto dto, Long userId) {

        SellerApplication sellerApplication = SellerApplication.createApplication(dto, userId);
        sellerApplicationRepository.save(sellerApplication);
        return SellerApplicationResponseDto.from(sellerApplication);
    }

    // 신청서 수정
    @Transactional
    public SellerApplicationResponseDto updateApplication(Long id, SellerApplicationRequestDto dto) {

        SellerApplication sellerApplication = sellerApplicationRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
        sellerApplication.updateApplication(dto);
        sellerApplicationRepository.save(sellerApplication);
        return SellerApplicationResponseDto.from(sellerApplication);
    }

    // 신청서 삭제
    @Transactional
    public void deleteApplication(Long id) {

        SellerApplication sellerApplication = sellerApplicationRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
        sellerApplicationRepository.delete(sellerApplication);
    }

    //신청서 승인 요청
    @Transactional
    public void requestApproval(Long id, Long userId) {

        SellerApplication sellerApplication = sellerApplicationRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));

        sellerApplication.setStatus(SellerApplicationStatus.APPROVAL_REQUESTED);
        sellerApplicationRepository.save(sellerApplication);

        // 관리자에게 승인 요청 알람 전송
        BackofficeRegisterDto dto = new BackofficeRegisterDto(
                userId,
                ServiceType.BACKOFFICE,
                null,
                ServiceTypeMapper.fromBusinessType(sellerApplication.getBusinessType()),
                sellerApplication.getBusinessName(),
                sellerApplication.getOwner()
        );

        String topic = "register";

        sendBackOfficeRegisterAfterCommit(topic, dto);

    }

    // 신청서 승인
    @Transactional(noRollbackFor = BusinessException.class)
    public SellerApplicationResponseDto approveApplication(Long id, Long userId, UserRole role) {

        SellerApplication sellerApplication = sellerApplicationRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));

        sellerApplication.startApproval();
        sellerApplicationRepository.saveAndFlush(sellerApplication);

        try {
            // 외부 서비스 호출 (OpenFeign 사용)
            registerExternalService(sellerApplication, userId, role);
        } catch (BusinessException e) {
            sellerApplication.failApproval();
            sellerApplicationRepository.save(sellerApplication);
            throw e;
        }

        sellerApplication.approve();
        sellerApplicationRepository.save(sellerApplication);

        // 신청자에게 승인 알람 전송
        ServiceRegisterRequestDto dto = new ServiceRegisterRequestDto(
                userId,
                ServiceType.BACKOFFICE,
                null,
                sellerApplication.getOwner(),
                Status.APPROVED
        );

        String topic = ServiceTypeMapper.fromBusinessType(sellerApplication.getBusinessType()).name().toLowerCase();
        sendRegisterResultAfterCommit(topic, dto);

        return SellerApplicationResponseDto.from(sellerApplication);
    }

    //신청서 거절
    @Transactional
    public SellerApplicationResponseDto rejectApplication(Long id, Long userId) {

        SellerApplication sellerApplication = sellerApplicationRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));

        sellerApplication.reject();
        sellerApplicationRepository.save(sellerApplication);

        // 신청자에게 거절 알람 전송
        ServiceRegisterRequestDto dto = new ServiceRegisterRequestDto(
                userId,
                ServiceType.BACKOFFICE,
                null,
                sellerApplication.getOwner(),
                Status.DECLINED
        );

        String topic = ServiceTypeMapper.fromBusinessType(sellerApplication.getBusinessType()).name().toLowerCase();
        sendRegisterResultAfterCommit(topic, dto);

        return SellerApplicationResponseDto.from(sellerApplication);
    }

    //외부 서비스 호출
    private void registerExternalService(SellerApplication sellerApplication, Long userId, UserRole role) {
        try {
            switch (sellerApplication.getBusinessType()) {
                case RESTAURANT:
                    restaurantClient.registerRestaurant(
                            ApplicationToRestaurantMapper.toRestaurantRequestDto(sellerApplication)
                    );
                    break;

                case PERFORMANCE:
                    performanceClient.registerPerformance(
                            ApplicationToPerformanceMapper.toPerformanceRequestDto(sellerApplication)
                    );
                    break;

                case EXHIBITION:
                    exhibitionClient.registerExhibition(
                            ApplicationToExhibitionMapper.toExhibitionRequestDto(sellerApplication)
                    );
                    break;

                default:
                    throw new IllegalArgumentException("알 수 없는 서비스 타입입니다.");
            }
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.EXTERNAL_SERVICE_FAILURE, e.getMessage());
        }
    }

    private void sendRegisterResultAfterCommit(String topic, ServiceRegisterRequestDto dto) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    kafkaMessagePublisher.sendRegisterResult(topic, null, dto);
                }
            });
        } else {
            kafkaMessagePublisher.sendRegisterResult(topic, null, dto);
        }
    }

    private void sendBackOfficeRegisterAfterCommit(String topic, BackofficeRegisterDto dto) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    kafkaMessagePublisher.sendBackOfficeRegister(topic, null, dto);
                }
            });
        } else {
            kafkaMessagePublisher.sendBackOfficeRegister(topic, null, dto);
        }
    }

}
