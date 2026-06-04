package com.r304.carrental.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AeFinance {
    private Long id;
    private Long orderId;
    private BigDecimal receivableAmount;
    private BigDecimal receivedAmount;
    private BigDecimal refundAmount;
    private String paymentMethod;
    private LocalDateTime paymentTime;
    private Integer invoiceStatus;
    private Integer financeStatus;
    private String remark;
}
