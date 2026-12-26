package com.tablelink.backoffice.onboarding.repository;

import com.tablelink.backoffice.onboarding.dtos.SellerApplicationResponseDto;
import com.tablelink.backoffice.onboarding.dtos.SellerApplicationSearchDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SellerApplicationRepositoryCustom {
    Page<SellerApplicationResponseDto> searchApplication(SellerApplicationSearchDto sellerApplicationSearchDto, Pageable pageable);
}
