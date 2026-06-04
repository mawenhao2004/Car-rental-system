package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdminDispatchRequestCreateRequest(
        @NotBlank String targetModelName,
        @NotNull @Min(1) @Max(50) Integer desiredCount,
        @NotNull @Min(1) @Max(3) Integer urgencyLevel,
        @NotBlank String reason
) {
}
