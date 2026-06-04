package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AdminStoreSaveRequest(
        Long id,
        @NotBlank String storeName,
        String contactName,
        String contactPhone,
        String city,
        @NotBlank String address,
        @NotNull BigDecimal lng,
        @NotNull BigDecimal lat,
        @NotNull Integer status,
        String staffUsername,
        String staffPassword
) {
}
