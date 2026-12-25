package com.tablelink.backoffice.onboarding.repository;

import com.tablelink.backoffice.onboarding.dtos.ApplicationResponseDto;
import com.tablelink.backoffice.onboarding.dtos.ApplicationSearchDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationRepositoryCustom {
    Page<ApplicationResponseDto> searchApplication(ApplicationSearchDto applicationSearchDto, Pageable pageable);
}
