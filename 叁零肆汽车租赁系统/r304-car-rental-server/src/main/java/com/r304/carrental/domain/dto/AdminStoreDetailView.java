package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AdminStoreDetailView {
    private Long storeId;
    private String storeName;
    private Integer totalVehicles;
    private Integer availableVehicles;
    private Integer rentingVehicles;
    private Integer dispatchVehicles;
    private Integer returningVehicles;
    private Integer maintenanceVehicles;
    private Integer accidentVehicles;
    private Integer suspendedVehicles;
    private Integer recentOrderCount;
    private BigDecimal recentReceivedAmount;
}
