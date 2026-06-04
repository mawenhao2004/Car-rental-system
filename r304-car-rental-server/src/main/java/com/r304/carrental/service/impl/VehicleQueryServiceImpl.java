package com.r304.carrental.service.impl;

import com.r304.carrental.domain.dto.TenantVehicleCardView;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.service.VehicleQueryService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class VehicleQueryServiceImpl implements VehicleQueryService {

    private final AeVehicleRepository aeVehicleRepository;

    public VehicleQueryServiceImpl(AeVehicleRepository aeVehicleRepository) {
        this.aeVehicleRepository = aeVehicleRepository;
    }

    @Override
    public List<TenantVehicleCardView> listTenantVehicles() {
        return aeVehicleRepository.findTenantVehicleCards();
    }

    @Override
    public Optional<TenantVehicleCardView> findTenantVehicle(Long id) {
        return aeVehicleRepository.findTenantVehicleCardById(id);
    }
}
