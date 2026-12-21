package com.tablelink.backoffice.user.dto;


import com.tablelink.backoffice.user.enums.UserRole;

public record Passport(
        Long userId,
        UserRole role
) {
}
