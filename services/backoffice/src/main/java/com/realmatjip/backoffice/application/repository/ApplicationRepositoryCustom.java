package com.realmatjip.backoffice.application.repository;

import com.realmatjip.backoffice.application.dtos.ApplicationResponseDto;
import com.realmatjip.backoffice.application.dtos.ApplicationSearchDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationRepositoryCustom {
    Page<ApplicationResponseDto> searchApplication(ApplicationSearchDto applicationSearchDto, Pageable pageable);
}
