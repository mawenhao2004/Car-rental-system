package com.r304.carrental.service;

import com.r304.carrental.domain.dto.TenantVehicleCardView;
import java.util.List;
import java.util.Optional;

public interface VehicleQueryService {
    List<TenantVehicleCardView> listTenantVehicles();

    Optional<TenantVehicleCardView> findTenantVehicle(Long id);
}
