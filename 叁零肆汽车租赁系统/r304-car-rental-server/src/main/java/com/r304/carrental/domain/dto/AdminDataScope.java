package com.r304.carrental.domain.dto;

public record AdminDataScope(
        Long adminUserId,
        boolean systemAdmin,
        Long storeId
) {
    public static AdminDataScope system(Long adminUserId) {
        return new AdminDataScope(adminUserId, true, null);
    }

    public static AdminDataScope store(Long adminUserId, Long storeId) {
        return new AdminDataScope(adminUserId, false, storeId);
    }
}
