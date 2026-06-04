package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.domain.dto.AssetLocationUpdateRequest;
import com.r304.carrental.service.AssetDispatchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vehicles")
public class AssetDispatchController {

    private final AssetDispatchService assetDispatchService;

    public AssetDispatchController(AssetDispatchService assetDispatchService) {
        this.assetDispatchService = assetDispatchService;
    }

    @PostMapping("/{vehicleId}/asset-location")
    public ApiResponse<Void> updateAssetLocation(@PathVariable Long vehicleId,
                                                 @Valid @RequestBody AssetLocationUpdateRequest request) {
        assetDispatchService.updateAssetLocation(vehicleId, request);
        return ApiResponse.ok("资产位置更新成功");
    }
}
