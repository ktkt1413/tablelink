package com.realmatjip.backoffice.user.dto;


import com.realmatjip.backoffice.user.enums.UserRole;

public record Passport(
        Long userId,
        UserRole role
) {
}
