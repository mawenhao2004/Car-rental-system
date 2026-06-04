package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AdminVehicleItemView {
    private Long id;
    private String vehicleNo;
    private String plateNo;
    private String brand;
    private String modelName;
    private String fuelType;
    private String color;
    private Integer seatCount;
    private Long storeId;
    private String storeName;
    private String status;
    private String internalStatus;
    private String remark;
    private BigDecimal dailyPrice;
    private BigDecimal depositAmount;
    private String coverImage;
    /** 预设 slug 或上传 URL，空则租户端按品牌名匹配 */
    private String brandLogo;
}
