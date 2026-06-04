package com.r304.carrental.service;

import com.r304.carrental.domain.dto.StoreMapView;
import com.r304.carrental.domain.dto.StoreBusinessStatusView;
import java.util.List;

public interface StoreMapService {
    List<StoreMapView> listStoreMapData();

    List<String> listVehicleBrands();

    StoreBusinessStatusView getStoreBusinessStatus(Long storeId);

    StoreBusinessStatusView updateStoreBusinessStatus(Long storeId, Long staffId, Integer status);
}
