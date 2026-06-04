package com.r304.carrental.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AeOrder {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long vehicleId;
    private Long pickupStoreId;
    private Long returnStoreId;
    private String orderStatus;
    private LocalDateTime pickupTime;
    private LocalDateTime returnTime;
    private LocalDateTime actualPickupTime;
    private LocalDateTime actualReturnTime;
    private Integer rentDays;
    private BigDecimal dailyPrice;
    private BigDecimal baseAmount;
    private BigDecimal remoteFee;
    private BigDecimal depositAmount;
    private BigDecimal discountAmount;
    private BigDecimal damageAmount;
    private BigDecimal payableAmount;
    private String remark;
}
