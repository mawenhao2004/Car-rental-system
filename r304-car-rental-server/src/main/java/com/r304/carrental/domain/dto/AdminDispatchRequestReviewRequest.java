package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminDispatchRequestReviewRequest(
        @NotBlank String action,
        Long vehicleId,
        String reviewerNote
) {
}
