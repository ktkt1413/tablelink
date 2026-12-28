package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.port.out.RejectSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.repository.SellerApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SellerApplicationRejectAdapter implements RejectSellerApplicationPort {

    private final SellerApplicationRepository repository;

    @Override
    public Optional<SellerApplicationDetail> rejectActiveById(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .map(application -> {
                    application.reject();
                    repository.save(application);
                    return SellerApplicationDetailMapper.toDetail(application);
                });
    }
}