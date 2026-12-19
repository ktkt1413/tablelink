package com.realmatjip.restaurant.users.dto;

import com.realmatjip.restaurant.users.enums.UserRole;

public record Passport(
        Long userId,
        UserRole role
) {
}

