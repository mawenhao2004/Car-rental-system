package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ReturnSettlementRequest(
        Long staffCheckerId,
        @NotNull @DecimalMin("0.00") BigDecimal endMileage,
        @NotNull @DecimalMin("0.00") BigDecimal damageAmount,
        String damageDesc,
        String damageImagePath,
        String paymentMethod
) {
}
