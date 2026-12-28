package com.tablelink.backoffice.onboarding.dtos;


import com.tablelink.backoffice.onboarding.application.command.CreateSellerApplicationCommand;
import com.tablelink.backoffice.onboarding.application.command.UpdateSellerApplicationCommand;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

    public CreateSellerApplicationCommand toCommand(Long userId) {
        return new CreateSellerApplicationCommand(
                userId,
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
                id, registrationNumber, businessName, owner, address, contactNumber, email
        );
    }

}
