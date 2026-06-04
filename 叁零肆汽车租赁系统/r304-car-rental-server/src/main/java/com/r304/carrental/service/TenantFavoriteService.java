package com.r304.carrental.service;

import com.r304.carrental.domain.dto.TenantFavoriteToggleView;
import com.r304.carrental.domain.dto.TenantVehicleCardView;
import java.util.List;

public interface TenantFavoriteService {
    List<Long> listFavoriteVehicleIds(Long userId);

    List<TenantVehicleCardView> listFavoriteVehicles(Long userId);

    TenantFavoriteToggleView toggleFavorite(Long userId, Long vehicleId);
}
