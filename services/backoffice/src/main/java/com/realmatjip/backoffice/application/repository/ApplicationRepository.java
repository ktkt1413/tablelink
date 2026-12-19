package com.realmatjip.backoffice.application.repository;


import com.realmatjip.backoffice.application.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long>, ApplicationRepositoryCustom {
    Optional<Application> findByIdAndDeletedAtIsNull(Long id);
}
