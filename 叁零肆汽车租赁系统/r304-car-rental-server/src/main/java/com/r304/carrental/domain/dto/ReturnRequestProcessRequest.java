package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;

public record ReturnRequestProcessRequest(
        @NotBlank String action,
        Long targetStoreId,
        String staffRemark
) {
}
