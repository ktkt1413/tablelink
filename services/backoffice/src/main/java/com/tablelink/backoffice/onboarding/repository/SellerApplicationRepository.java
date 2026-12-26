package com.tablelink.backoffice.onboarding.repository;


import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SellerApplicationRepository extends JpaRepository<SellerApplication, Long>, SellerApplicationRepositoryCustom {
    Optional<SellerApplication> findByIdAndDeletedAtIsNull(Long id);
}
