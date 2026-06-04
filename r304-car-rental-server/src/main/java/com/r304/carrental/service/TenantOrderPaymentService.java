package com.r304.carrental.service;

public interface TenantOrderPaymentService {
    void payOrder(Long orderId, Long userId, String paymentMethod);
}
