package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdminUserSaveRequest(
        Long id,
        @NotBlank String role,
        String adminType,
        Long storeId,
        @NotBlank String phone,
        String nickname,
        String password,
        String realName,
        String idCard,
        @NotNull Integer realNameStatus,
        @NotNull Integer status
) {
}
