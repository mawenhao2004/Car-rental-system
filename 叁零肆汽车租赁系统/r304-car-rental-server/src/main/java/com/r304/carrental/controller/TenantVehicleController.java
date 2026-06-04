package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.config.UserAuthInterceptor;
import com.r304.carrental.domain.dto.CreateOrderRequest;
import com.r304.carrental.domain.dto.PayOrderRequest;
import com.r304.carrental.domain.dto.TenantPenaltyPayRequest;
import com.r304.carrental.domain.dto.TenantStoreOptionView;
import com.r304.carrental.domain.dto.TenantOrderItemView;
import com.r304.carrental.domain.dto.TenantVehicleCardView;
import com.r304.carrental.domain.dto.UserSession;
import com.r304.carrental.repository.AeStoreRepository;
import com.r304.carrental.service.NoticeService;
import com.r304.carrental.service.TenantOrderPaymentService;
import com.r304.carrental.service.TenantOrderService;
import com.r304.carrental.service.SettlementService;
import com.r304.carrental.service.VehicleQueryService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/vehicles")
public class TenantVehicleController {

    private final VehicleQueryService vehicleQueryService;
    private final TenantOrderService tenantOrderService;
    private final TenantOrderPaymentService tenantOrderPaymentService;
    private final SettlementService settlementService;
    private final AeStoreRepository aeStoreRepository;
    private final NoticeService noticeService;

    public TenantVehicleController(VehicleQueryService vehicleQueryService,
                                   TenantOrderService tenantOrderService,
                                   TenantOrderPaymentService tenantOrderPaymentService,
                                   SettlementService settlementService,
                                   AeStoreRepository aeStoreRepository,
                                   NoticeService noticeService) {
        this.vehicleQueryService = vehicleQueryService;
        this.tenantOrderService = tenantOrderService;
        this.tenantOrderPaymentService = tenantOrderPaymentService;
        this.settlementService = settlementService;
        this.aeStoreRepository = aeStoreRepository;
        this.noticeService = noticeService;
    }

    @GetMapping
    public ApiResponse<List<TenantVehicleCardView>> listVehicles() {
        return ApiResponse.ok(vehicleQueryService.listTenantVehicles());
    }

    @GetMapping("/stores")
    public ApiResponse<List<TenantStoreOptionView>> listStoreOptions() {
        return ApiResponse.ok(aeStoreRepository.findAllForTenantOptions());
    }

    @GetMapping("/theme-video")
    public ApiResponse<String> getTenantThemeVideo() {
        return ApiResponse.ok("ok", noticeService.getTenantHomeVideoUrl());
    }

    @GetMapping("/item/{id}")
    public ApiResponse<TenantVehicleCardView> getVehicle(@PathVariable Long id) {
        Optional<TenantVehicleCardView> row = vehicleQueryService.findTenantVehicle(id);
        if (row.isEmpty()) {
            return new ApiResponse<>(false, "车辆不存在或已下架", null);
        }
        return ApiResponse.ok(row.get());
    }

    @PostMapping("/orders")
    public ApiResponse<Long> createOrder(@RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session,
                                         @Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.ok("订单创建成功", tenantOrderService.createOrder(session.id(), request));
    }

    @GetMapping("/orders/me")
    public ApiResponse<List<TenantOrderItemView>> listMyOrders(
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(tenantOrderService.listUserOrders(session.id()));
    }

    @PostMapping("/orders/{orderId}/pay")
    public ApiResponse<Void> payOrder(@PathVariable Long orderId,
                                      @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session,
                                      @Valid @RequestBody PayOrderRequest request) {
        tenantOrderPaymentService.payOrder(orderId, session.id(), request.paymentMethod());
        return ApiResponse.ok("支付成功");
    }

    @PostMapping("/orders/{orderId}/cancel")
    public ApiResponse<Void> cancelOrder(@PathVariable Long orderId,
                                         @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        tenantOrderService.cancelOrder(session.id(), orderId);
        return ApiResponse.ok("订单已取消");
    }

    @PostMapping("/orders/{orderId}/penalty/pay")
    public ApiResponse<Void> payPenalty(@PathVariable Long orderId,
                                        @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session,
                                        @Valid @RequestBody TenantPenaltyPayRequest request) {
        settlementService.payTenantPenalty(orderId, session.id(), request.paymentMethod());
        return ApiResponse.ok("罚金缴纳成功");
    }
}
