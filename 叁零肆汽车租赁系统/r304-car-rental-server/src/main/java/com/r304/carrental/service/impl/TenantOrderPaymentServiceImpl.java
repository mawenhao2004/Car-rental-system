package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.domain.entity.AeFinance;
import com.r304.carrental.domain.entity.AeOrder;
import com.r304.carrental.domain.entity.AeVehicle;
import com.r304.carrental.domain.enums.OrderStatus;
import com.r304.carrental.domain.enums.VehicleStatus;
import com.r304.carrental.repository.AeFinanceRepository;
import com.r304.carrental.repository.AeOrderRepository;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.service.DictService;
import com.r304.carrental.service.TenantOrderPaymentService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantOrderPaymentServiceImpl implements TenantOrderPaymentService {

    private final AeOrderRepository aeOrderRepository;
    private final AeFinanceRepository aeFinanceRepository;
    private final AeVehicleRepository aeVehicleRepository;
    private final DictService dictService;

    public TenantOrderPaymentServiceImpl(AeOrderRepository aeOrderRepository,
                                         AeFinanceRepository aeFinanceRepository,
                                         AeVehicleRepository aeVehicleRepository,
                                         DictService dictService) {
        this.aeOrderRepository = aeOrderRepository;
        this.aeFinanceRepository = aeFinanceRepository;
        this.aeVehicleRepository = aeVehicleRepository;
        this.dictService = dictService;
    }

    @Override
    @Transactional
    public void payOrder(Long orderId, Long userId, String paymentMethod) {
        AeOrder order = aeOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("订单不存在: " + orderId));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("订单不属于当前用户");
        }

        if (!OrderStatus.WAIT_PAY.equals(order.getOrderStatus())) {
            throw new BusinessException("当前订单状态不允许支付");
        }
        AeVehicle vehicle = aeVehicleRepository.findById(order.getVehicleId())
                .orElseThrow(() -> new NotFoundException("车辆不存在: " + order.getVehicleId()));
        if (!VehicleStatus.AVAILABLE.equals(vehicle.getStatus())) {
            throw new BusinessException("当前车辆状态不可租，请刷新后重试");
        }

        String normalizedPaymentMethod = normalizePaymentMethod(paymentMethod);
        dictService.ensureOrderStatusExists(OrderStatus.WAIT_PICKUP);
        dictService.ensureVehicleStatusExists(VehicleStatus.RENTED);
        aeOrderRepository.updateOrderStatus(orderId, OrderStatus.WAIT_PICKUP);
        aeVehicleRepository.updateStatus(vehicle.getId(), VehicleStatus.RENTED);

        AeFinance aeFinance = aeFinanceRepository.findByOrderId(orderId).orElseGet(AeFinance::new);
        aeFinance.setOrderId(orderId);
        aeFinance.setReceivableAmount(order.getPayableAmount());
        aeFinance.setReceivedAmount(order.getPayableAmount());
        aeFinance.setRefundAmount(BigDecimal.ZERO);
        aeFinance.setPaymentMethod(normalizedPaymentMethod);
        aeFinance.setPaymentTime(LocalDateTime.now());
        aeFinance.setInvoiceStatus(0);
        aeFinance.setFinanceStatus(3);
        aeFinance.setRemark("租客端支付");

        if (aeFinance.getId() == null) {
            aeFinanceRepository.save(aeFinance);
        } else {
            aeFinanceRepository.update(aeFinance);
        }
    }

    private String normalizePaymentMethod(String rawPaymentMethod) {
        String value = rawPaymentMethod == null ? "" : rawPaymentMethod.trim().toLowerCase();
        return switch (value) {
            case "wechat", "alipay", "bank" -> value;
            default -> throw new BusinessException("不支持的支付方式");
        };
    }
}
