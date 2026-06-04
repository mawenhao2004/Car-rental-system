package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.config.StaffAuthInterceptor;
import com.r304.carrental.domain.dto.StaffSession;
import com.r304.carrental.domain.dto.StoreBusinessStatusView;
import com.r304.carrental.domain.dto.StoreMapView;
import com.r304.carrental.service.StoreMapService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff/stores")
public class StoreMapController {

    private final StoreMapService storeMapService;

    public StoreMapController(StoreMapService storeMapService) {
        this.storeMapService = storeMapService;
    }

    @GetMapping("/map")
    public ApiResponse<List<StoreMapView>> listStoreMapData() {
        return ApiResponse.ok(storeMapService.listStoreMapData());
    }

    @GetMapping("/brands")
    public ApiResponse<List<String>> listVehicleBrands() {
        return ApiResponse.ok(storeMapService.listVehicleBrands());
    }

    @GetMapping("/business-status")
    public ApiResponse<StoreBusinessStatusView> getBusinessStatus(HttpServletRequest request) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        return ApiResponse.ok(storeMapService.getStoreBusinessStatus(session.storeId()));
    }

    @PostMapping("/business-status")
    public ApiResponse<StoreBusinessStatusView> updateBusinessStatus(@RequestParam Integer status, HttpServletRequest request) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        return ApiResponse.ok(storeMapService.updateStoreBusinessStatus(session.storeId(), session.staffId(), status));
    }
}
