package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.config.StaffAuthInterceptor;
import com.r304.carrental.domain.dto.StaffSession;
import com.r304.carrental.domain.dto.StaffSettlementItemView;
import com.r304.carrental.domain.dto.StaffSettlementSubmitRequest;
import com.r304.carrental.service.SettlementService;
import com.r304.carrental.service.VehicleImageStorageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/staff/settlements")
public class StaffSettlementController {

    private final SettlementService settlementService;
    private final VehicleImageStorageService vehicleImageStorageService;

    public StaffSettlementController(SettlementService settlementService, VehicleImageStorageService vehicleImageStorageService) {
        this.settlementService = settlementService;
        this.vehicleImageStorageService = vehicleImageStorageService;
    }

    @GetMapping
    public ApiResponse<List<StaffSettlementItemView>> listPendingSettlements(HttpServletRequest request) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        return ApiResponse.ok(settlementService.listStaffPendingSettlements(session.storeId()));
    }

    @PostMapping("/{orderId}/submit")
    public ApiResponse<Void> submitSettlement(@PathVariable Long orderId,
                                              @Valid @RequestBody StaffSettlementSubmitRequest body,
                                              HttpServletRequest request) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        settlementService.submitStaffSettlement(orderId, session.storeId(), session.staffId(), body);
        return ApiResponse.ok("结算信息已保存");
    }

    @PostMapping("/{orderId}/finalize")
    public ApiResponse<Void> finalizeSettlement(@PathVariable Long orderId, HttpServletRequest request) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        settlementService.finalizeStaffSettlement(orderId, session.storeId());
        return ApiResponse.ok("结算已完成");
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, String>> uploadSettlementImage(@RequestParam("file") MultipartFile file) {
        try {
            String url = vehicleImageStorageService.store(file);
            return ApiResponse.ok(Map.of("url", url));
        } catch (IllegalArgumentException e) {
            return new ApiResponse<>(false, e.getMessage(), null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "上传失败：" + e.getMessage(), null);
        }
    }
}
