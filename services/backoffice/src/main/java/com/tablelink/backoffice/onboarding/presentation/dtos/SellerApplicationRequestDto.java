package com.tablelink.backoffice.onboarding.presentation.dtos;

import com.tablelink.backoffice.onboarding.application.access.SellerAccess;

import com.tablelink.backoffice.onboarding.application.command.CreateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SellerApplicationRequestDto {

    @NotNull(message = "사업자 등록번호는 필수입니다.")
    private Long registrationNumber;

    @NotBlank(message = "사업장명은 필수입니다.")
    private String businessName;

    @NotBlank(message = "대표자명은 필수입니다.")
    private String owner;

    private Long sellerId;

    @NotBlank(message = "주소는 필수입니다.")
    private String address;

    @NotBlank(message = "연락처는 필수입니다.")
    private String contactNumber;

    @NotBlank(message = "이메일은 필수입니다.")
    private String email;

    public CreateSellerApplicationCommand toCommand(SellerAccess access) {
        return new CreateSellerApplicationCommand(
                access,
                sellerId,
                registrationNumber,
                businessName,
                owner,
                address,
                contactNumber,
                email
        );
    }

    public UpdateSellerApplicationCommand toUpdateCommand(Long id) {
        return new UpdateSellerApplicationCommand(
                id,
                registrationNumber,
                businessName,
                owner,
                address,
                contactNumber,
                email
        );
    }

}
