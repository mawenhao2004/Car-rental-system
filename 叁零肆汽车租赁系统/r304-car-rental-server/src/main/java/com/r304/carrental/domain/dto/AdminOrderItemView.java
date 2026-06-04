package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AdminOrderItemView {
    private Long id;
    private String orderNo;
    private String customerPhone;
    private String vehicleName;
    private String pickupStoreName;
    private String returnStoreName;
    private String orderStatus;
    private BigDecimal payableAmount;
    private BigDecimal receivableAmount;
    private BigDecimal receivedAmount;
    private BigDecimal outstandingAmount;
    private Integer settlementStatus;
    private BigDecimal remoteFee;
    private BigDecimal damageAmount;
}
