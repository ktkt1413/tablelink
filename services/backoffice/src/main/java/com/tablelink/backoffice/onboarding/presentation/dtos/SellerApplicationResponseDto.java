package com.tablelink.backoffice.onboarding.presentation.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    private String status;

    @JsonFormat(pattern = "HH:mm")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "HH:mm")
    private LocalDateTime updatedAt;

    public static SellerApplicationResponseDto fromDetail(
            SellerApplicationDetail detail
    ) {
        return SellerApplicationResponseDto.builder()
                .id(detail.id())
                .sellerId(detail.sellerId())
                .registrationNumber(detail.registrationNumber())
                .businessName(detail.businessName())
                .owner(detail.owner())
                .address(detail.address())
                .contactNumber(detail.contactNumber())
                .email(detail.email())
                .status(detail.status())
                .createdAt(detail.createdAt())
                .updatedAt(detail.updatedAt())
                .build();
    }
}