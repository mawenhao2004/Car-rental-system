package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;

public record ReturnRequestCreateRequest(
        @NotBlank String returnType,
        Long targetStoreId,
        String desiredCity,
        String desiredAddress,
        String tenantRemark
) {
}
