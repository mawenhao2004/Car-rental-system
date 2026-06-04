package com.r304.carrental.domain.dto;

public record AdminFinanceQuery(
        String orderNo,
        String customerPhone,
        String paymentMethod,
        String depositStatus,
        Long storeId
) {
}
