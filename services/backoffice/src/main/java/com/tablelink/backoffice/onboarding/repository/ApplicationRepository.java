package com.tablelink.backoffice.onboarding.repository;


import com.tablelink.backoffice.onboarding.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long>, ApplicationRepositoryCustom {
    Optional<Application> findByIdAndDeletedAtIsNull(Long id);
}
