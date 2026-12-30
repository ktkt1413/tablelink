package com.tablelink.backoffice.common.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.util.Optional;

@Getter
@AllArgsConstructor
@ToString
public class SellerOwnershipScope {
    private final Long sellerId;

    public static SellerOwnershipScope of(Long sellerId) {
        return new SellerOwnershipScope(sellerId);
    }

    public static Optional<SellerOwnershipScope> optionalOf(Long sellerId) {
        return Optional.ofNullable(sellerId).map(SellerOwnershipScope::new);
    }
}