package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;

public record TenantPenaltyPayRequest(
        @NotBlank(message = "支付方式不能为空")
        String paymentMethod
) {
}
