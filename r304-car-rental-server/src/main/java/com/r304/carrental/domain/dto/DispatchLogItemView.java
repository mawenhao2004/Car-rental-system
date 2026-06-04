package com.r304.carrental.domain.dto;

import java.time.LocalDateTime;

public record DispatchLogItemView(
        Long id,
        Long storeId,
        Long staffId,
        Long vehicleId,
        String plateNo,
        String brand,
        String modelName,
        String actionText,
        Long targetStoreId,
        String targetStoreName,
        Long orderId,
        LocalDateTime createTime
) {
}
