package com.tablelink.backoffice.user.port.out;

import java.util.Optional;

public interface LoadApplicationOwnerPort {

    Optional<ApplicationOwner> findActiveApplicationOwner(Long applicationId);

    record ApplicationOwner(Long sellerId) {
    }
}