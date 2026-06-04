package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminMaintenanceRequestCreateRequest(
        @NotNull Long vehicleId,
        @NotBlank String costType,
        @NotBlank String issueDesc,
        @NotNull @DecimalMin("0.00") BigDecimal estimatedCost,
        LocalDateTime occurredTime
) {
}
