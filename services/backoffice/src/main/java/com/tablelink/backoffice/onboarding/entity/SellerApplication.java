package com.tablelink.backoffice.onboarding.entity;


import com.tablelink.backoffice.onboarding.dtos.SellerApplicationRequestDto;
import com.tablelink.backoffice.common.enums.SellerApplicationStatus;
import com.tablelink.backoffice.common.enums.BusinessType;
import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "application")
@SQLDelete(sql = "UPDATE application SET deleted_at= NOW() WHERE id =?")
@SQLRestriction("deleted_at IS NULL")
public class SellerApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sellerId;

    private Long registrationNumber;

    private String businessName;

    private String owner;

    @Enumerated(EnumType.STRING)
    private BusinessType businessType;

    private String address;

    private String contactNumber;

    private String email;

    private SellerApplicationStatus status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @CreatedDate
    private LocalDateTime createdAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @LastModifiedDate
    private LocalDateTime updatedAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    //생성

    public static SellerApplication createApplication(SellerApplicationRequestDto dto, Long userId) {
        Long sellerIdToUse = (dto.getSellerId() != null) ? dto.getSellerId() : userId;

        return SellerApplication.builder()
                .sellerId(sellerIdToUse)
                .registrationNumber(dto.getRegistrationNumber())
                .businessName(dto.getBusinessName())
                .owner(dto.getOwner())
                .businessType(dto.getBusinessType())
                .address(dto.getAddress())
                .contactNumber(dto.getContactNumber())
                .email(dto.getEmail())
                .status(SellerApplicationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
    }

    //수정
    public void updateApplication(SellerApplicationRequestDto dto) {
        this.registrationNumber = dto.getRegistrationNumber();
        this.businessName = dto.getBusinessName();
        this.owner = dto.getOwner();
        this.businessType = dto.getBusinessType();
        this.address = dto.getAddress();
        this.contactNumber = dto.getContactNumber();
        this.email = dto.getEmail();
        this.updatedAt = LocalDateTime.now();
    }

    // 신청서 승인 처리 시작
    public void startApproval() {
        if (this.status == SellerApplicationStatus.APPROVAL_REQUESTED) {
            this.status = SellerApplicationStatus.APPROVING;
            this.updatedAt = LocalDateTime.now();
        } else {
            throw new BusinessException(ErrorCode.INVALID_APPLICATION_STATUS, "승인 요청된 신청서만 승인 처리할 수 있습니다.");
        }
    }

    // 신청서 승인 완료
    public void approve() {
        if (this.status == SellerApplicationStatus.APPROVING) {
            this.status = SellerApplicationStatus.APPROVED;
            this.updatedAt = LocalDateTime.now();
        } else {
            throw new BusinessException(ErrorCode.INVALID_APPLICATION_STATUS, "승인 처리 중인 신청서만 승인 완료할 수 있습니다.");
        }
    }

    // 신청서 승인 실패
    public void failApproval() {
        if (this.status == SellerApplicationStatus.APPROVING) {
            this.status = SellerApplicationStatus.APPROVAL_FAILED;
            this.updatedAt = LocalDateTime.now();
        } else {
            throw new BusinessException(ErrorCode.INVALID_APPLICATION_STATUS, "승인 처리 중인 신청서만 승인 실패 처리할 수 있습니다.");
        }
    }

    // 신청서 거절
    public void reject() {
        if (this.status == SellerApplicationStatus.APPROVAL_REQUESTED) {
            this.status = SellerApplicationStatus.REJECTED;
            this.updatedAt = LocalDateTime.now();
        } else {
            throw new BusinessException(ErrorCode.INVALID_APPLICATION_STATUS, "승인 요청된 신청서만 거절할 수 있습니다.");
        }
    }
}
