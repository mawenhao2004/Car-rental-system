package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class StaffSettlementItemView {
    private Long orderId;
    private String orderNo;
    private String customerPhone;
    private String vehicleName;
    private String plateNo;
    private LocalDateTime returnTime;
    private BigDecimal payableAmount;
    private BigDecimal receivableAmount;
    private BigDecimal receivedAmount;
    private BigDecimal outstandingAmount;
    private Integer settlementStatus;
    private String settlementPayMethod;
    private String damageDesc;
    private String damageImagePath;
}
