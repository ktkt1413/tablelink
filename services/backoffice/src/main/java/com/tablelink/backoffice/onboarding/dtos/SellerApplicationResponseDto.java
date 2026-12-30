package com.tablelink.backoffice.onboarding.dtos;


import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import com.tablelink.backoffice.common.enums.SellerApplicationStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SellerApplicationResponseDto {

    private Long id;
    private Long sellerId;
    private Long registrationNumber;
    private String businessName;
    private String owner;

    private String address;
    private String contactNumber;
    private String email;
    private SellerApplicationStatus status;

    @JsonFormat(pattern = "HH:mm")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "HH:mm")
    private LocalDateTime updatedAt;

    public static SellerApplicationResponseDto from(SellerApplication sellerApplication) {
        return SellerApplicationResponseDto.builder()
                .id(sellerApplication.getId())
                .sellerId(sellerApplication.getSellerId())
                .registrationNumber(sellerApplication.getRegistrationNumber())
                .businessName(sellerApplication.getBusinessName())
                .owner(sellerApplication.getOwner())
                .address(sellerApplication.getAddress())
                .contactNumber(sellerApplication.getContactNumber())
                .email(sellerApplication.getEmail())
                .status(sellerApplication.getStatus())
                .createdAt(sellerApplication.getCreatedAt())
                .updatedAt(sellerApplication.getUpdatedAt())
                .build();
    }
    public static SellerApplicationResponseDto fromDetail(SellerApplicationDetail detail) {
        return SellerApplicationResponseDto.builder()
                .id(detail.id())
                .sellerId(detail.sellerId())
                .registrationNumber(detail.registrationNumber())
                .businessName(detail.businessName())
                .owner(detail.owner())
                .address(detail.address())
                .contactNumber(detail.contactNumber())
                .email(detail.email())
                .status(detail.status() == null
                        ? null : SellerApplicationStatus.valueOf(detail.status()))
                .createdAt(detail.createdAt())
                .updatedAt(detail.updatedAt())
                .build();
    }

}
