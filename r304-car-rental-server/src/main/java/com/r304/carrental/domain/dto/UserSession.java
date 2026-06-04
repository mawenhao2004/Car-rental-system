package com.r304.carrental.domain.dto;

public record UserSession(
        Long id,
        String role,
        String adminType,
        Long storeId,
        String phone,
        String nickname
) {
}
