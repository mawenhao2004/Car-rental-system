package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminBrandLogoReplaceRequest(
        @NotBlank String brand,
        @NotBlank String brandLogo
) {
}
