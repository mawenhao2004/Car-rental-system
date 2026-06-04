package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.config.StaffAuthInterceptor;
import com.r304.carrental.config.UserAuthInterceptor;
import com.r304.carrental.domain.dto.ReturnRequestCreateRequest;
import com.r304.carrental.domain.dto.AdminDataScope;
import com.r304.carrental.domain.dto.ReturnRequestItemView;
import com.r304.carrental.domain.dto.ReturnRequestProcessRequest;
import com.r304.carrental.domain.dto.StaffSession;
import com.r304.carrental.domain.dto.UserSession;
import com.r304.carrental.service.ReturnRequestService;
import com.r304.carrental.service.AdminDataScopeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReturnRequestController {

    private final ReturnRequestService returnRequestService;
    private final AdminDataScopeService adminDataScopeService;

    public ReturnRequestController(ReturnRequestService returnRequestService,
                                   AdminDataScopeService adminDataScopeService) {
        this.returnRequestService = returnRequestService;
        this.adminDataScopeService = adminDataScopeService;
    }

    @PostMapping("/api/tenant/vehicles/orders/{orderId}/return-request")
    public ApiResponse<Long> createTenantReturnRequest(@PathVariable Long orderId,
                                                       @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session,
                                                       @Valid @RequestBody ReturnRequestCreateRequest request) {
        return ApiResponse.ok("还车申请提交成功", returnRequestService.createTenantRequest(orderId, session.id(), request));
    }

    @GetMapping("/api/tenant/vehicles/orders/me/return-requests")
    public ApiResponse<List<ReturnRequestItemView>> listTenantReturnRequests(
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(returnRequestService.listTenantRequests(session.id()));
    }

    @GetMapping("/api/staff/return-requests")
    public ApiResponse<List<ReturnRequestItemView>> listStaffReturnRequests(HttpServletRequest request) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        return ApiResponse.ok(returnRequestService.listStaffRequests(session.storeId()));
    }

    @PostMapping("/api/staff/return-requests/{requestId}/process")
    public ApiResponse<Void> processByStaff(@PathVariable Long requestId,
                                            @Valid @RequestBody ReturnRequestProcessRequest body,
                                            HttpServletRequest request) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        returnRequestService.processByStaff(requestId, session.staffId(), session.storeId(), body);
        return ApiResponse.ok("还车申请处理成功");
    }

    @GetMapping("/api/admin/dashboard/return-requests")
    public ApiResponse<List<ReturnRequestItemView>> listAdminReturnRequests(
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        AdminDataScope scope = adminDataScopeService.resolveScope(session.id());
        return ApiResponse.ok(returnRequestService.listAdminRequests(scope.systemAdmin() ? null : scope.storeId()));
    }
}
