package com.r304.carrental.domain.dto;

import java.time.Instant;

public record LoginUserView(
        Long id,
        String role,
        String adminType,
        Long storeId,
        String phone,
        String nickname,
        Integer realNameStatus,
        boolean newlyRegistered,
        String token,
        Instant expiresAt
) {
}
