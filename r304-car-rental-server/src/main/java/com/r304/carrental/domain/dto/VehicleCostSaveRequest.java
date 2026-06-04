package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VehicleCostSaveRequest(
        Long id,
        @NotNull Long vehicleId,
        @NotNull Long storeId,
        @NotBlank String costType,
        @NotNull @DecimalMin("0.00") BigDecimal amount,
        String description,
        LocalDateTime costTime
) {
}
