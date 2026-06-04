package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record AdminMaintenanceRequestReviewRequest(
        @NotBlank String action,
        @DecimalMin("0.00") BigDecimal actualCost,
        String reviewerNote
) {
}
