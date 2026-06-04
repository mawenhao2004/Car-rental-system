package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class FinanceExportRow {
    private Long financeId;
    private String orderNo;
    private String customerPhone;
    private String pickupStoreName;
    private String returnStoreName;
    private BigDecimal receivableAmount;
    private BigDecimal receivedAmount;
    private BigDecimal refundAmount;
    private String paymentMethod;
    private LocalDateTime paymentTime;
    private Integer financeStatus;
    private String remark;
}
