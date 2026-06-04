package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class StoreMapView {
    private Long id;
    private String storeName;
    private String contactPhone;
    private String address;
    private BigDecimal lng;
    private BigDecimal lat;
    private Integer vehicleCount;
    private Integer availableCount;
    private Integer status;
    private LocalDateTime businessStartTime;
    private LocalDateTime businessPauseTime;
    private LocalDateTime lastBusinessActionTime;
    private List<StoreVehicleInventoryView> vehicles;
}
