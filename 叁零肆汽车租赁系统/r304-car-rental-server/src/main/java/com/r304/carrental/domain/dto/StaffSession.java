package com.r304.carrental.domain.dto;

public record StaffSession(
        Long staffId,
        Long storeId,
        String username
) {
}
