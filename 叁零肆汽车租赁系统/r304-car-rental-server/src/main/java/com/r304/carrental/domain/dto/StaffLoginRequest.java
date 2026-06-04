package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;

public record StaffLoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {
}
