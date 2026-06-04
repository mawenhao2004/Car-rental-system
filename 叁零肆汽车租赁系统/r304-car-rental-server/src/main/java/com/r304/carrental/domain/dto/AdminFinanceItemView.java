package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminFinanceItemView {
    private Long financeId;
    private Long storeId;
    private String storeName;
    private Long vehicleId;
    private String vehicleName;
    private String orderNo;
    private String customerPhone;
    private String paymentMethod;
    private Integer financeStatus;
    private BigDecimal receivableAmount;
    private BigDecimal receivedAmount;
    private BigDecimal outstandingAmount;
    private BigDecimal rentIncome;
    private BigDecimal penaltyIncome;
    private BigDecimal depositAmount;
    private String depositStatus;
    private String remark;
    private LocalDateTime paymentTime;
}
