package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.config.StaffAuthInterceptor;
import com.r304.carrental.domain.dto.StaffPickupOrderView;
import com.r304.carrental.domain.dto.StaffSession;
import com.r304.carrental.service.StaffPickupService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff/orders")
public class StaffPickupController {

    private final StaffPickupService staffPickupService;

    public StaffPickupController(StaffPickupService staffPickupService) {
        this.staffPickupService = staffPickupService;
    }

    @GetMapping("/wait-pickup")
    public ApiResponse<List<StaffPickupOrderView>> listWaitPickupOrders(HttpServletRequest request) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        return ApiResponse.ok(staffPickupService.listWaitPickupOrders(session.storeId()));
    }

    @PostMapping("/{orderId}/pickup-confirm")
    public ApiResponse<Void> confirmPickup(@PathVariable Long orderId, HttpServletRequest request) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        staffPickupService.confirmPickup(orderId, session.storeId());
        return ApiResponse.ok("已确认客户取车");
    }
}
