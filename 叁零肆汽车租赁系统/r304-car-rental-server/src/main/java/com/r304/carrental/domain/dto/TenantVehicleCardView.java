package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class TenantVehicleCardView {
    private Long id;
    private String vehicleNo;
    private String plateNo;
    private String brand;
    private String series;
    private String modelName;
    private String color;
    private Integer seatCount;
    private String fuelType;
    private BigDecimal dailyPrice;
    private BigDecimal depositAmount;
    private String coverImage;
    /** 品牌 logo：预设 slug 或自定义 URL；空则前端按品牌匹配内置图标 */
    private String brandLogo;
    private String status;
    private LocalDateTime createTime;
    private Long storeId;
    private String storeName;
    private String address;
    /** 门店管理员维护的车辆详细信息 */
    private String remark;
}
