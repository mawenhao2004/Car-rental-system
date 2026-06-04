package com.r304.carrental.domain.entity;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AeVehicle {
    private Long id;
    private String vehicleNo;
    private String plateNo;
    private String brand;
    private String series;
    private String modelName;
    private BigDecimal dailyPrice;
    private BigDecimal depositAmount;
    private Long storeId;
    private String status;
    private BigDecimal mileageTotal;
    private String remark;
}
