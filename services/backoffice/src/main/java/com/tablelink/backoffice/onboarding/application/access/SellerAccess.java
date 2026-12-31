package com.tablelink.backoffice.onboarding.application.access;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;

public record SellerAccess(Long userId, Role role) {

    public enum Role {
        SELLER,
        MASTER
    }

    public SellerAccess {
        if (userId == null || role == null) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
    }

    public Long forCreation(Long requestedSellerId) {
        Long sellerId = forSearch(requestedSellerId);

        return sellerId == null ? userId : sellerId;
    }

    public Long forSearch(Long requestedSellerId) {
        if (role == Role.MASTER) {
            return requestedSellerId;
        }

        if (requestedSellerId != null
                && !userId.equals(requestedSellerId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        return userId;
    }
}