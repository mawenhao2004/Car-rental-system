package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.config.UserAuthInterceptor;
import com.r304.carrental.domain.dto.TenantFavoriteToggleView;
import com.r304.carrental.domain.dto.TenantVehicleCardView;
import com.r304.carrental.domain.dto.UserSession;
import com.r304.carrental.service.TenantFavoriteService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/favorites")
public class TenantFavoriteController {

    private final TenantFavoriteService tenantFavoriteService;

    public TenantFavoriteController(TenantFavoriteService tenantFavoriteService) {
        this.tenantFavoriteService = tenantFavoriteService;
    }

    @GetMapping("/ids")
    public ApiResponse<List<Long>> listFavoriteIds(
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(tenantFavoriteService.listFavoriteVehicleIds(session.id()));
    }

    @GetMapping("/vehicles")
    public ApiResponse<List<TenantVehicleCardView>> listFavoriteVehicles(
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(tenantFavoriteService.listFavoriteVehicles(session.id()));
    }

    @PostMapping("/{vehicleId}/toggle")
    public ApiResponse<TenantFavoriteToggleView> toggleFavorite(
            @PathVariable Long vehicleId,
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        TenantFavoriteToggleView view = tenantFavoriteService.toggleFavorite(session.id(), vehicleId);
        String message = view.favorited() ? "已加入收藏" : "已取消收藏";
        return ApiResponse.ok(message, view);
    }
}
