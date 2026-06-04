package com.r304.carrental.service;

import com.r304.carrental.domain.dto.CreateOrderRequest;
import com.r304.carrental.domain.dto.TenantOrderItemView;
import java.util.List;

public interface TenantOrderService {
    Long createOrder(Long userId, CreateOrderRequest request);

    List<TenantOrderItemView> listUserOrders(Long userId);

    void cancelOrder(Long userId, Long orderId);
}
