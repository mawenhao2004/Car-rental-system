package com.r304.carrental.domain.dto;

public record AdminOrderQuery(
        String orderNo,
        String customerPhone,
        String orderStatus,
        Long storeId
) {
}
