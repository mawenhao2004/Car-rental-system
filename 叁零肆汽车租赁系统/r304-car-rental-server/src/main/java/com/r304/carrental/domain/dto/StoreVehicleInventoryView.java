package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class StoreVehicleInventoryView {
    private Long vehicleId;
    private Long orderId;
    private String brand;
    private String modelName;
    private String plateNo;
    private String status;
    private BigDecimal dailyPrice;
}
