package com.r304.carrental.service;

import com.r304.carrental.domain.dto.AssetLocationUpdateRequest;

public interface AssetDispatchService {
    void updateAssetLocation(Long vehicleId, AssetLocationUpdateRequest request);
}
