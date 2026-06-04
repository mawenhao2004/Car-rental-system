package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record StaffSettlementSubmitRequest(
        @NotNull @DecimalMin("0.00") BigDecimal endMileage,
        @NotNull @DecimalMin("0.00") BigDecimal damageAmount,
        @NotNull @DecimalMin("0.00") BigDecimal violationAmount,
        String damageDesc,
        String violationDesc,
        String damageImagePath,
        String violationImagePath
) {
}
