package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AssetLocationUpdateRequest(
        @NotNull Long orderId,
        @NotBlank String action,
        Long targetStoreId
) {
}
