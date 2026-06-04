package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class VehicleCostItemView {
    private Long id;
    private Long vehicleId;
    private String vehicleName;
    private String plateNo;
    private Long storeId;
    private String storeName;
    private String costType;
    private BigDecimal amount;
    private String description;
    private LocalDateTime costTime;
}
