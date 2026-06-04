package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminStoreCloseRequest(
        @NotBlank @Size(max = 500) String reason,
        Long transferVehicleToStoreId,
        Boolean disableStaff
) {
}
