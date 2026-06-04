package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.domain.dto.CreateOrderRequest;
import com.r304.carrental.domain.dto.TenantOrderItemView;
import com.r304.carrental.domain.entity.AeOrder;
import com.r304.carrental.domain.entity.AeVehicle;
import com.r304.carrental.domain.enums.OrderStatus;
import com.r304.carrental.domain.enums.VehicleStatus;
import com.r304.carrental.repository.AeOrderRepository;
import com.r304.carrental.repository.AeStoreRepository;
import com.r304.carrental.repository.AeUserRepository;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.service.DictService;
import com.r304.carrental.service.TenantOrderService;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantOrderServiceImpl implements TenantOrderService {

    private static final DateTimeFormatter ORDER_NO_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final AeOrderRepository aeOrderRepository;
    private final AeUserRepository aeUserRepository;
    private final AeVehicleRepository aeVehicleRepository;
    private final AeStoreRepository aeStoreRepository;
    private final DictService dictService;

    public TenantOrderServiceImpl(AeOrderRepository aeOrderRepository,
                                  AeUserRepository aeUserRepository,
                                  AeVehicleRepository aeVehicleRepository,
                                  AeStoreRepository aeStoreRepository,
                                  DictService dictService) {
        this.aeOrderRepository = aeOrderRepository;
        this.aeUserRepository = aeUserRepository;
        this.aeVehicleRepository = aeVehicleRepository;
        this.aeStoreRepository = aeStoreRepository;
        this.dictService = dictService;
    }

    @Override
    @Transactional
    public Long createOrder(Long userId, CreateOrderRequest request) {
        var user = aeUserRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("用户不存在: " + userId));
        if (!Integer.valueOf(1).equals(user.getRealNameStatus())) {
            throw new BusinessException("请先完成实名认证后再下单");
        }
        AeVehicle vehicle = aeVehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new NotFoundException("车辆不存在: " + request.vehicleId()));
        if (!VehicleStatus.AVAILABLE.equals(vehicle.getStatus())) {
            throw new BusinessException("当前车辆状态不可租，请选择其他车辆");
        }
        aeStoreRepository.findById(request.pickupStoreId())
                .orElseThrow(() -> new NotFoundException("取车门店不存在: " + request.pickupStoreId()));
        aeStoreRepository.findById(request.returnStoreId())
                .orElseThrow(() -> new NotFoundException("还车门店不存在: " + request.returnStoreId()));

        if (request.returnTime().isBefore(request.pickupTime()) || request.returnTime().isEqual(request.pickupTime())) {
            throw new BusinessException("还车时间必须晚于取车时间");
        }

        dictService.ensureOrderStatusExists(OrderStatus.WAIT_PAY);
        BigDecimal baseAmount = vehicle.getDailyPrice().multiply(BigDecimal.valueOf(request.rentDays()));
        BigDecimal payableAmount = baseAmount;
        String orderNo = "AE" + request.pickupTime().format(ORDER_NO_TIME);

        return aeOrderRepository.insertOrder(
                orderNo,
                userId,
                request.vehicleId(),
                request.pickupStoreId(),
                request.returnStoreId(),
                OrderStatus.WAIT_PAY,
                request.pickupTime(),
                request.returnTime(),
                request.rentDays(),
                vehicle.getDailyPrice(),
                baseAmount,
                vehicle.getDepositAmount(),
                payableAmount,
                request.remark()
        );
    }

    @Override
    public List<TenantOrderItemView> listUserOrders(Long userId) {
        return aeOrderRepository.findByUserIdForTenant(userId);
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, Long orderId) {
        AeOrder order = aeOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("订单不存在: " + orderId));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("订单不属于当前用户");
        }
        if (!OrderStatus.WAIT_PAY.equals(order.getOrderStatus())) {
            throw new BusinessException("仅待支付订单可取消");
        }
        dictService.ensureOrderStatusExists(OrderStatus.CANCELLED);
        aeOrderRepository.updateOrderStatus(orderId, OrderStatus.CANCELLED);
    }
}
