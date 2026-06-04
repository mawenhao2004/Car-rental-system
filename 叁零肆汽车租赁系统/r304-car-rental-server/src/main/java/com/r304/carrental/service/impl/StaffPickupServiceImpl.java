package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.domain.dto.StaffPickupOrderView;
import com.r304.carrental.domain.entity.AeOrder;
import com.r304.carrental.domain.enums.OrderStatus;
import com.r304.carrental.repository.AeOrderRepository;
import com.r304.carrental.service.DictService;
import com.r304.carrental.service.StaffPickupService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffPickupServiceImpl implements StaffPickupService {

    private final AeOrderRepository aeOrderRepository;
    private final DictService dictService;

    public StaffPickupServiceImpl(AeOrderRepository aeOrderRepository, DictService dictService) {
        this.aeOrderRepository = aeOrderRepository;
        this.dictService = dictService;
    }

    @Override
    public List<StaffPickupOrderView> listWaitPickupOrders(Long staffStoreId) {
        return aeOrderRepository.findWaitPickupOrdersByStoreId(staffStoreId, OrderStatus.WAIT_PICKUP);
    }

    @Override
    @Transactional
    public void confirmPickup(Long orderId, Long staffStoreId) {
        AeOrder order = aeOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("订单不存在: " + orderId));
        if (!staffStoreId.equals(order.getPickupStoreId())) {
            throw new BusinessException("仅取车门店店员可确认客户取车");
        }
        if (!OrderStatus.WAIT_PICKUP.equals(order.getOrderStatus())) {
            throw new BusinessException("当前订单状态不允许确认取车");
        }

        dictService.ensureOrderStatusExists(OrderStatus.RENTING);
        int updated = aeOrderRepository.confirmPickup(
                orderId,
                OrderStatus.WAIT_PICKUP,
                OrderStatus.RENTING,
                LocalDateTime.now()
        );
        if (updated == 0) {
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }
    }
}
