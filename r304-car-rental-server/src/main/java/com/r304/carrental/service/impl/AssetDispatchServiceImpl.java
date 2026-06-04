package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.domain.dto.AssetLocationUpdateRequest;
import com.r304.carrental.domain.entity.AeOrder;
import com.r304.carrental.domain.entity.AeVehicle;
import com.r304.carrental.domain.enums.AssetDispatchAction;
import com.r304.carrental.domain.enums.VehicleStatus;
import com.r304.carrental.repository.AeOrderRepository;
import com.r304.carrental.repository.AeStoreRepository;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.service.AssetDispatchService;
import com.r304.carrental.service.DictService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssetDispatchServiceImpl implements AssetDispatchService {

    private final AeVehicleRepository aeVehicleRepository;
    private final AeOrderRepository aeOrderRepository;
    private final AeStoreRepository aeStoreRepository;
    private final DictService dictService;

    public AssetDispatchServiceImpl(AeVehicleRepository aeVehicleRepository,
                                    AeOrderRepository aeOrderRepository,
                                    AeStoreRepository aeStoreRepository,
                                    DictService dictService) {
        this.aeVehicleRepository = aeVehicleRepository;
        this.aeOrderRepository = aeOrderRepository;
        this.aeStoreRepository = aeStoreRepository;
        this.dictService = dictService;
    }

    @Override
    @Transactional
    public void updateAssetLocation(Long vehicleId, AssetLocationUpdateRequest request) {
        AeVehicle vehicle = aeVehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new NotFoundException("车辆不存在: " + vehicleId));
        AeOrder order = aeOrderRepository.findById(request.orderId())
                .orElseThrow(() -> new NotFoundException("订单不存在: " + request.orderId()));

        if (!order.getVehicleId().equals(vehicle.getId())) {
            throw new BusinessException("订单与车辆不匹配");
        }

        AssetDispatchAction action;
        try {
            action = AssetDispatchAction.from(request.action());
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("不支持的资产调度动作: " + request.action());
        }

        switch (action) {
            case STAY -> handleStay(vehicleId, request.targetStoreId(), order.getReturnStoreId());
            case RETURN -> handleReturn(vehicleId);
        }
    }

    private void handleStay(Long vehicleId, Long targetStoreId, Long defaultReturnStoreId) {
        Long newStoreId = targetStoreId != null ? targetStoreId : defaultReturnStoreId;
        aeStoreRepository.findById(newStoreId)
                .orElseThrow(() -> new NotFoundException("目标门店不存在: " + newStoreId));
        dictService.ensureVehicleStatusExists(VehicleStatus.PENDING_DISPATCH);
        aeVehicleRepository.updateStoreAndStatus(vehicleId, newStoreId, VehicleStatus.PENDING_DISPATCH);
    }

    private void handleReturn(Long vehicleId) {
        dictService.ensureVehicleStatusExists(VehicleStatus.RETURNING);
        aeVehicleRepository.updateStatus(vehicleId, VehicleStatus.RETURNING);
    }
}
