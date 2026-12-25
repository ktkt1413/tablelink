package com.tablelink.backoffice.onboarding.repository;


import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<SellerApplication, Long>, ApplicationRepositoryCustom {
    Optional<SellerApplication> findByIdAndDeletedAtIsNull(Long id);
}
