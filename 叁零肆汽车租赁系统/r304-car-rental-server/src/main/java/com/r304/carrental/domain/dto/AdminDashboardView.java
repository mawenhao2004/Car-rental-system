package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class AdminDashboardView {
    private Integer userCount;
    private Integer storeCount;
    private Integer vehicleCount;
    private Integer orderCount;
    private BigDecimal totalReceivedAmount;
    private List<FinanceExportRow> recentFinances;
}
