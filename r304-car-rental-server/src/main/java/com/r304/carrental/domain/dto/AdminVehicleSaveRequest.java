package com.r304.carrental.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AdminVehicleSaveRequest(
        Long id,
        String vehicleNo,
        @NotBlank String plateNo,
        @NotBlank String brand,
        @NotBlank String modelName,
        /** 能源类型，与租客端「能源」展示一致，如：汽油、纯电 */
        String fuelType,
        /** 车身配色 */
        String color,
        /** 座位数 */
        Integer seatCount,
        Long storeId,
        @NotBlank String status,
        @NotNull BigDecimal dailyPrice,
        /** 车辆押金；可为空，按 0 处理 */
        BigDecimal depositAmount,
        /** 封面，多张时英文逗号分隔；可为空 */
        String coverImage,
        /** 品牌 logo：预设 slug（mercedes、bmw 等）或上传后的 URL；可为空表示按品牌自动 */
        String brandLogo,
        /** 车辆详细信息（配置、排量等） */
        String remark
) {
}
