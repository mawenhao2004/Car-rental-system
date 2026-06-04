package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AdminStoreRevenueSummaryView {
    private Long storeId;
    private String storeName;
    private Integer orderCount;
    private BigDecimal rentIncome;
    private BigDecimal penaltyIncome;
    private BigDecimal depositAmount;
    private BigDecimal totalReceivedAmount;
    private BigDecimal outstandingAmount;
}
