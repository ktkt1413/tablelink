package com.tablelink.restaurant.users.dto;

import com.tablelink.restaurant.users.enums.UserRole;

public record Passport(
        Long userId,
        UserRole role
) {
}

