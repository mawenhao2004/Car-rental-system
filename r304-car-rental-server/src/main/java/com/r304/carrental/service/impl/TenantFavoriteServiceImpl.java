package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.domain.dto.TenantFavoriteToggleView;
import com.r304.carrental.domain.dto.TenantVehicleCardView;
import com.r304.carrental.repository.AeVehicleFavoriteRepository;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.service.TenantFavoriteService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantFavoriteServiceImpl implements TenantFavoriteService {

    private final AeVehicleFavoriteRepository aeVehicleFavoriteRepository;
    private final AeVehicleRepository aeVehicleRepository;

    public TenantFavoriteServiceImpl(AeVehicleFavoriteRepository aeVehicleFavoriteRepository,
                                     AeVehicleRepository aeVehicleRepository) {
        this.aeVehicleFavoriteRepository = aeVehicleFavoriteRepository;
        this.aeVehicleRepository = aeVehicleRepository;
    }

    @Override
    public List<Long> listFavoriteVehicleIds(Long userId) {
        return aeVehicleFavoriteRepository.findVehicleIdsByUserId(userId);
    }

    @Override
    public List<TenantVehicleCardView> listFavoriteVehicles(Long userId) {
        return aeVehicleRepository.findTenantFavoriteVehicleCards(userId);
    }

    @Override
    @Transactional
    public TenantFavoriteToggleView toggleFavorite(Long userId, Long vehicleId) {
        aeVehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new NotFoundException("车辆不存在: " + vehicleId));
        if (aeVehicleFavoriteRepository.exists(userId, vehicleId)) {
            aeVehicleFavoriteRepository.delete(userId, vehicleId);
            return new TenantFavoriteToggleView(vehicleId, false);
        }
        aeVehicleFavoriteRepository.insert(userId, vehicleId);
        return new TenantFavoriteToggleView(vehicleId, true);
    }
}
