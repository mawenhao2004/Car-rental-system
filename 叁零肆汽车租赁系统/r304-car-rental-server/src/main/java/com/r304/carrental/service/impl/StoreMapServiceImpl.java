package com.r304.carrental.service.impl;

import com.r304.carrental.domain.dto.StoreMapView;
import com.r304.carrental.domain.dto.StoreBusinessStatusView;
import com.r304.carrental.domain.enums.StoreStatus;
import com.r304.carrental.repository.AeStoreRepository;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.service.StoreMapService;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class StoreMapServiceImpl implements StoreMapService {

    private final AeStoreRepository aeStoreRepository;
    private final AeVehicleRepository aeVehicleRepository;

    public StoreMapServiceImpl(AeStoreRepository aeStoreRepository,
                               AeVehicleRepository aeVehicleRepository) {
        this.aeStoreRepository = aeStoreRepository;
        this.aeVehicleRepository = aeVehicleRepository;
    }

    @Override
    public List<String> listVehicleBrands() {
        return aeVehicleRepository.listDistinctBrands();
    }

    @Override
    public List<StoreMapView> listStoreMapData() {
        List<StoreMapView> stores = aeStoreRepository.findAllForMap();
        for (StoreMapView store : stores) {
            store.setVehicles(aeVehicleRepository.findByStoreId(store.getId()));
        }
        return stores;
    }

    @Override
    public StoreBusinessStatusView getStoreBusinessStatus(Long storeId) {
        return aeStoreRepository.findBusinessStatus(storeId);
    }

    @Override
    public StoreBusinessStatusView updateStoreBusinessStatus(Long storeId, Long staffId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new IllegalArgumentException("营业状态仅支持 0 或 1");
        }
        var store = aeStoreRepository.findEntityById(storeId).orElse(null);
        if (store != null && Integer.valueOf(StoreStatus.CLOSED).equals(store.getStatus())) {
            throw new IllegalArgumentException("门店已永久关闭，请通过管理员重新开业");
        }
        aeStoreRepository.updateStoreStatus(storeId, status);
        aeStoreRepository.insertBusinessLog(storeId, staffId, status == 1 ? "OPEN" : "PAUSE", LocalDateTime.now());
        return aeStoreRepository.findBusinessStatus(storeId);
    }
}
