package com.tablelink.backoffice.onboarding.infrastructure.persistence.repository;


import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SellerApplicationRepository extends JpaRepository<SellerApplicationJpaEntity, Long>, SellerApplicationRepositoryCustom {
    Optional<SellerApplicationJpaEntity> findByIdAndDeletedAtIsNull(Long id);
}
