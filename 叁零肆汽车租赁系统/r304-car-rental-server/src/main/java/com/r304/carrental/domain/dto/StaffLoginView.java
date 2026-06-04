package com.r304.carrental.domain.dto;

import java.time.Instant;

public record StaffLoginView(
        String token,
        Long storeId,
        String storeName,
        String username,
        Instant expiresAt
) {
}
