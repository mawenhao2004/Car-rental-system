package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RealNameSubmitRequest(
        @NotBlank String realName,
        @NotBlank
        @Pattern(regexp = "^\\d{17}[\\dXx]$", message = "身份证号需为 18 位（最后一位可为 X）")
        String idCard
) {
}
