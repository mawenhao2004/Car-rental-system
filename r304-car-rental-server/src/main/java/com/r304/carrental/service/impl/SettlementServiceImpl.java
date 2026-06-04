package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.domain.dto.ReturnSettlementRequest;
import com.r304.carrental.domain.dto.ReturnSettlementResult;
import com.r304.carrental.domain.dto.StaffSettlementItemView;
import com.r304.carrental.domain.dto.StaffSettlementSubmitRequest;
import com.r304.carrental.domain.entity.AeCheck;
import com.r304.carrental.domain.entity.AeFinance;
import com.r304.carrental.domain.entity.AeOrder;
import com.r304.carrental.domain.entity.AeStore;
import com.r304.carrental.domain.entity.AeVehicle;
import com.r304.carrental.domain.enums.OrderStatus;
import com.r304.carrental.domain.enums.VehicleStatus;
import com.r304.carrental.repository.AeCheckRepository;
import com.r304.carrental.repository.AeFinanceRepository;
import com.r304.carrental.repository.AeOrderRepository;
import com.r304.carrental.repository.AeStoreRepository;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.service.DictService;
import com.r304.carrental.service.DistanceService;
import com.r304.carrental.service.SettlementService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettlementServiceImpl implements SettlementService {

    private final AeOrderRepository aeOrderRepository;
    private final AeStoreRepository aeStoreRepository;
    private final AeVehicleRepository aeVehicleRepository;
    private final AeCheckRepository aeCheckRepository;
    private final AeFinanceRepository aeFinanceRepository;
    private final DistanceService distanceService;
    private final DictService dictService;

    public SettlementServiceImpl(AeOrderRepository aeOrderRepository,
                                 AeStoreRepository aeStoreRepository,
                                 AeVehicleRepository aeVehicleRepository,
                                 AeCheckRepository aeCheckRepository,
                                 AeFinanceRepository aeFinanceRepository,
                                 DistanceService distanceService,
                                 DictService dictService) {
        this.aeOrderRepository = aeOrderRepository;
        this.aeStoreRepository = aeStoreRepository;
        this.aeVehicleRepository = aeVehicleRepository;
        this.aeCheckRepository = aeCheckRepository;
        this.aeFinanceRepository = aeFinanceRepository;
        this.distanceService = distanceService;
        this.dictService = dictService;
    }

    @Override
    @Transactional
    public ReturnSettlementResult settleReturnOrder(Long orderId, ReturnSettlementRequest request) {
        AeOrder order = aeOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("订单不存在: " + orderId));
        AeVehicle vehicle = aeVehicleRepository.findById(order.getVehicleId())
                .orElseThrow(() -> new NotFoundException("车辆不存在: " + order.getVehicleId()));

        if (!OrderStatus.RENTING.equals(order.getOrderStatus()) && !OrderStatus.WAIT_CHECK.equals(order.getOrderStatus())) {
            throw new BusinessException("当前订单状态不允许执行还车结算");
        }

        if (request.endMileage().compareTo(vehicle.getMileageTotal()) < 0) {
            throw new BusinessException("还车里程不能小于车辆当前累计里程");
        }

        AeStore pickupStore = aeStoreRepository.findById(order.getPickupStoreId())
                .orElseThrow(() -> new NotFoundException("取车门店不存在: " + order.getPickupStoreId()));
        AeStore returnStore = aeStoreRepository.findById(order.getReturnStoreId())
                .orElseThrow(() -> new NotFoundException("还车门店不存在: " + order.getReturnStoreId()));

        BigDecimal distanceKm = BigDecimal.ZERO;
        BigDecimal remoteUnitPrice = dictService.getRemoteFeeUnitPrice();
        BigDecimal remoteFee = BigDecimal.ZERO;

        if (!order.getPickupStoreId().equals(order.getReturnStoreId())) {
            distanceKm = distanceService.calculateDistanceKm(pickupStore, returnStore);
            remoteFee = distanceKm.multiply(remoteUnitPrice).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal finalReceivable = order.getBaseAmount()
                .add(remoteFee)
                .add(request.damageAmount())
                .subtract(defaultIfNull(order.getDiscountAmount()))
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        dictService.ensureOrderStatusExists(OrderStatus.WAIT_CHECK);
        aeOrderRepository.updateSettlement(
                orderId,
                remoteFee,
                request.damageAmount(),
                finalReceivable,
                OrderStatus.WAIT_CHECK,
                LocalDateTime.now()
        );

        saveOrUpdateCheck(order, vehicle, request);
        saveOrUpdateFinance(orderId, finalReceivable, request.paymentMethod());
        aeVehicleRepository.updateMileage(vehicle.getId(), request.endMileage());
        dictService.ensureVehicleStatusExists(VehicleStatus.PENDING_DISPATCH);
        aeVehicleRepository.updateStatus(vehicle.getId(), VehicleStatus.PENDING_DISPATCH);

        return new ReturnSettlementResult(
                orderId,
                distanceKm,
                remoteUnitPrice,
                remoteFee,
                request.damageAmount(),
                finalReceivable
        );
    }

    @Override
    public List<StaffSettlementItemView> listStaffPendingSettlements(Long staffStoreId) {
        return aeOrderRepository.findWaitCheckOrdersByStoreId(staffStoreId, OrderStatus.WAIT_CHECK);
    }

    @Override
    @Transactional
    public ReturnSettlementResult submitStaffSettlement(Long orderId, Long staffStoreId, Long staffId, StaffSettlementSubmitRequest request) {
        AeOrder order = aeOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("订单不存在: " + orderId));
        if (!staffStoreId.equals(order.getReturnStoreId())) {
            throw new BusinessException("仅还车门店店员可提交结算");
        }
        if (!OrderStatus.WAIT_CHECK.equals(order.getOrderStatus())) {
            throw new BusinessException("当前订单状态不允许提交结算");
        }

        AeVehicle vehicle = aeVehicleRepository.findById(order.getVehicleId())
                .orElseThrow(() -> new NotFoundException("车辆不存在: " + order.getVehicleId()));
        if (request.endMileage().compareTo(vehicle.getMileageTotal()) < 0) {
            throw new BusinessException("还车里程不能小于车辆当前累计里程");
        }

        AeStore pickupStore = aeStoreRepository.findById(order.getPickupStoreId())
                .orElseThrow(() -> new NotFoundException("取车门店不存在: " + order.getPickupStoreId()));
        AeStore returnStore = aeStoreRepository.findById(order.getReturnStoreId())
                .orElseThrow(() -> new NotFoundException("还车门店不存在: " + order.getReturnStoreId()));

        BigDecimal distanceKm = BigDecimal.ZERO;
        BigDecimal remoteUnitPrice = dictService.getRemoteFeeUnitPrice();
        BigDecimal remoteFee = BigDecimal.ZERO;
        if (!order.getPickupStoreId().equals(order.getReturnStoreId())) {
            distanceKm = distanceService.calculateDistanceKm(pickupStore, returnStore);
            remoteFee = distanceKm.multiply(remoteUnitPrice).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal damageAmount = defaultIfNull(request.damageAmount()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal violationAmount = defaultIfNull(request.violationAmount()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal penaltyAmount = damageAmount.add(violationAmount);

        BigDecimal finalReceivable = order.getBaseAmount()
                .add(remoteFee)
                .add(penaltyAmount)
                .subtract(defaultIfNull(order.getDiscountAmount()))
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        // 结算录入阶段保留“待核验/待结算”，暂不完结订单
        dictService.ensureOrderStatusExists(OrderStatus.WAIT_CHECK);
        aeOrderRepository.updateSettlement(
                orderId,
                remoteFee,
                penaltyAmount,
                finalReceivable,
                OrderStatus.WAIT_CHECK,
                LocalDateTime.now()
        );

        saveOrUpdateCheckWithViolation(order, vehicle, staffId, request);
        aeVehicleRepository.updateMileage(vehicle.getId(), request.endMileage());
        dictService.ensureVehicleStatusExists(VehicleStatus.RETURNING);
        aeVehicleRepository.updateStatus(vehicle.getId(), VehicleStatus.RETURNING);
        saveOrUpdateFinanceForSettlement(orderId, order.getPayableAmount(), finalReceivable, penaltyAmount);

        return new ReturnSettlementResult(
                orderId,
                distanceKm,
                remoteUnitPrice,
                remoteFee,
                penaltyAmount,
                finalReceivable
        );
    }

    @Override
    @Transactional
    public void payTenantPenalty(Long orderId, Long userId, String paymentMethod) {
        AeOrder order = aeOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("订单不存在: " + orderId));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("订单不属于当前用户");
        }
        if (!OrderStatus.WAIT_CHECK.equals(order.getOrderStatus())) {
            throw new BusinessException("当前订单状态不允许缴纳罚金");
        }
        AeFinance finance = aeFinanceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BusinessException("结算尚未生成，暂不可缴纳罚金"));
        BigDecimal outstanding = defaultIfNull(finance.getReceivableAmount()).subtract(defaultIfNull(finance.getReceivedAmount()));
        if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("当前订单无待缴罚金");
        }
        finance.setReceivedAmount(finance.getReceivableAmount());
        finance.setPaymentMethod(normalizePaymentMethod(paymentMethod));
        finance.setPaymentTime(LocalDateTime.now());
        finance.setFinanceStatus(2);
        finance.setRemark("租客已缴纳罚金，待店员结算完成");
        aeFinanceRepository.update(finance);
    }

    @Override
    @Transactional
    public void finalizeStaffSettlement(Long orderId, Long staffStoreId) {
        AeOrder order = aeOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("订单不存在: " + orderId));
        if (!staffStoreId.equals(order.getReturnStoreId())) {
            throw new BusinessException("仅还车门店店员可完成结算");
        }
        if (!OrderStatus.WAIT_CHECK.equals(order.getOrderStatus())) {
            throw new BusinessException("当前订单状态不允许完成结算");
        }
        AeFinance finance = aeFinanceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BusinessException("结算尚未生成，无法完成结算"));
        BigDecimal outstanding = defaultIfNull(finance.getReceivableAmount()).subtract(defaultIfNull(finance.getReceivedAmount()));
        if (outstanding.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("用户罚金尚未缴清，不能完成结算");
        }
        dictService.ensureOrderStatusExists(OrderStatus.COMPLETED);
        aeOrderRepository.updateOrderStatus(orderId, OrderStatus.COMPLETED);
        dictService.ensureVehicleStatusExists(VehicleStatus.AVAILABLE);
        aeVehicleRepository.updateStatus(order.getVehicleId(), VehicleStatus.AVAILABLE);
        finance.setFinanceStatus(1);
        finance.setRemark("店员已确认结算完成");
        aeFinanceRepository.update(finance);
    }

    private void saveOrUpdateCheck(AeOrder order, AeVehicle vehicle, ReturnSettlementRequest request) {
        AeCheck aeCheck = aeCheckRepository.findByOrderId(order.getId()).orElseGet(AeCheck::new);
        aeCheck.setOrderId(order.getId());
        aeCheck.setCheckType("return");
        aeCheck.setStartMileage(vehicle.getMileageTotal());
        aeCheck.setEndMileage(request.endMileage());
        aeCheck.setDamageAmount(request.damageAmount());
        aeCheck.setDamageDesc(request.damageDesc());
        aeCheck.setDamageImagePath(request.damageImagePath());
        aeCheck.setStaffCheckerId(request.staffCheckerId());
        aeCheck.setCheckTime(LocalDateTime.now());
        aeCheck.setRemark("还车结算生成");

        if (aeCheck.getId() == null) {
            aeCheckRepository.save(aeCheck);
        } else {
            aeCheckRepository.update(aeCheck);
        }
    }

    private void saveOrUpdateCheckWithViolation(AeOrder order, AeVehicle vehicle, Long staffId, StaffSettlementSubmitRequest request) {
        AeCheck aeCheck = aeCheckRepository.findByOrderId(order.getId()).orElseGet(AeCheck::new);
        BigDecimal damageAmount = defaultIfNull(request.damageAmount());
        BigDecimal violationAmount = defaultIfNull(request.violationAmount());
        aeCheck.setOrderId(order.getId());
        aeCheck.setCheckType("return");
        aeCheck.setStartMileage(vehicle.getMileageTotal());
        aeCheck.setEndMileage(request.endMileage());
        aeCheck.setDamageAmount(damageAmount.add(violationAmount).setScale(2, RoundingMode.HALF_UP));
        aeCheck.setDamageDesc(buildDamageDesc(request.damageDesc(), request.violationDesc(), violationAmount));
        aeCheck.setDamageImagePath(truncateImagePaths(joinImagePaths(request.damageImagePath(), request.violationImagePath())));
        aeCheck.setStaffCheckerId(staffId);
        aeCheck.setCheckTime(LocalDateTime.now());
        aeCheck.setRemark("还车结算录入");
        if (aeCheck.getId() == null) {
            aeCheckRepository.save(aeCheck);
        } else {
            aeCheckRepository.update(aeCheck);
        }
    }

    private void saveOrUpdateFinance(Long orderId, BigDecimal finalReceivable, String paymentMethod) {
        AeFinance aeFinance = aeFinanceRepository.findByOrderId(orderId).orElseGet(AeFinance::new);
        aeFinance.setOrderId(orderId);
        aeFinance.setReceivableAmount(finalReceivable);
        aeFinance.setReceivedAmount(finalReceivable);
        aeFinance.setRefundAmount(BigDecimal.ZERO);
        aeFinance.setPaymentMethod(paymentMethod == null ? "offline" : paymentMethod);
        aeFinance.setPaymentTime(LocalDateTime.now());
        aeFinance.setInvoiceStatus(0);
        aeFinance.setFinanceStatus(1);
        aeFinance.setRemark("还车结算更新");

        if (aeFinance.getId() == null) {
            aeFinanceRepository.save(aeFinance);
        } else {
            aeFinanceRepository.update(aeFinance);
        }
    }

    private void saveOrUpdateFinanceForSettlement(Long orderId, BigDecimal basePayable, BigDecimal finalReceivable, BigDecimal penaltyAmount) {
        AeFinance finance = aeFinanceRepository.findByOrderId(orderId).orElseGet(AeFinance::new);
        BigDecimal originalPaid = defaultIfNull(finance.getReceivedAmount());
        BigDecimal basePaid = originalPaid.min(defaultIfNull(basePayable)).setScale(2, RoundingMode.HALF_UP);
        finance.setOrderId(orderId);
        finance.setReceivableAmount(finalReceivable);
        finance.setReceivedAmount(basePaid);
        finance.setRefundAmount(BigDecimal.ZERO);
        if (finance.getPaymentMethod() == null || finance.getPaymentMethod().isBlank()) {
            finance.setPaymentMethod("offline");
        }
        finance.setInvoiceStatus(0);
        finance.setFinanceStatus(penaltyAmount.compareTo(BigDecimal.ZERO) > 0 ? 0 : 2);
        finance.setRemark(penaltyAmount.compareTo(BigDecimal.ZERO) > 0
                ? "已生成罚金，待租客缴纳"
                : "无罚金，待店员确认结算完成");
        if (finance.getId() == null) {
            finance.setPaymentTime(LocalDateTime.now());
            aeFinanceRepository.save(finance);
        } else {
            aeFinanceRepository.update(finance);
        }
    }

    private String normalizePaymentMethod(String rawPaymentMethod) {
        String value = rawPaymentMethod == null ? "" : rawPaymentMethod.trim().toLowerCase();
        return switch (value) {
            case "wechat", "alipay", "bank" -> value;
            default -> throw new BusinessException("不支持的支付方式");
        };
    }

    private String buildDamageDesc(String damageDesc, String violationDesc, BigDecimal violationAmount) {
        String damage = trimToNull(damageDesc);
        String violation = trimToNull(violationDesc);
        if (violation == null) {
            return damage;
        }
        String violationLine = "违章说明：" + violation + "（金额 ¥" + violationAmount.setScale(2, RoundingMode.HALF_UP) + "）";
        if (damage == null) {
            return violationLine;
        }
        return damage + "\n" + violationLine;
    }

    private String joinImagePaths(String damageImagePath, String violationImagePath) {
        String a = trimToNull(damageImagePath);
        String b = trimToNull(violationImagePath);
        if (a == null) return b;
        if (b == null) return a;
        return a + "," + b;
    }

    private String truncateImagePaths(String paths) {
        if (paths == null) {
            return null;
        }
        return paths.length() <= 255 ? paths : paths.substring(0, 255);
    }

    private String trimToNull(String text) {
        if (text == null) return null;
        String t = text.trim();
        return t.isEmpty() ? null : t;
    }

    private BigDecimal defaultIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
