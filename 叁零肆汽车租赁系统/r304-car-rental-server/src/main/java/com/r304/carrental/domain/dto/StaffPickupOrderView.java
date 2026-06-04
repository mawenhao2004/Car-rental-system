package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class StaffPickupOrderView {
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String userPhone;
    private String vehicleName;
    private String plateNo;
    private LocalDateTime pickupTime;
    private LocalDateTime returnTime;
    private BigDecimal payableAmount;
}
