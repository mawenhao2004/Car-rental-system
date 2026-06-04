package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DispatchLogCreateRequest(
        @NotNull Long vehicleId,
        String plateNo,
        String brand,
        String modelName,
        @NotBlank String actionText,
        Long targetStoreId,
        String targetStoreName,
        Long orderId
) {
}
