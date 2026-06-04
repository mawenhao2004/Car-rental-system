package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CreateOrderRequest(
        @NotNull Long vehicleId,
        @NotNull Long pickupStoreId,
        @NotNull Long returnStoreId,
        @NotNull LocalDateTime pickupTime,
        @NotNull LocalDateTime returnTime,
        @NotNull @Min(1) Integer rentDays,
        String remark
) {
}
