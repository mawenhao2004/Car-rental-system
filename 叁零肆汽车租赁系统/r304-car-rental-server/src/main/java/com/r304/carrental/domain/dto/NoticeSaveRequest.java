package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NoticeSaveRequest(
        Long id,
        @NotBlank @Size(max = 100, message = "公告标题不能超过100字") String title,
        @NotBlank @Size(max = 500, message = "公告内容不能超过500字") String content,
        @NotBlank String status,
        @NotNull @Max(9999) Integer sortNo
) {
}
