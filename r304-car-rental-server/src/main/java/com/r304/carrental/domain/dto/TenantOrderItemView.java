package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class TenantOrderItemView {
    private Long id;
    private String orderNo;
    private String vehicleName;
    private String pickupStoreName;
    private String returnStoreName;
    private String orderStatus;
    private BigDecimal payableAmount;
    private BigDecimal remoteFee;
    private BigDecimal receivableAmount;
    private BigDecimal receivedAmount;
    private BigDecimal penaltyAmount;
    private BigDecimal outstandingPenaltyAmount;
    private Integer settlementStatus;
    private String settlementPayMethod;
    private LocalDateTime pickupTime;
    private LocalDateTime returnTime;
}
