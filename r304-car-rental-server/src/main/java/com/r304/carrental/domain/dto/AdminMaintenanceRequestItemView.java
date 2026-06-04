package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminMaintenanceRequestItemView {
    private Long id;
    private Long storeId;
    private String storeName;
    private Long requesterAdminId;
    private String requesterName;
    private Long vehicleId;
    private String vehicleName;
    private String plateNo;
    private String costType;
    private String issueDesc;
    private BigDecimal estimatedCost;
    private LocalDateTime occurredTime;
    private String status;
    private Long reviewerAdminId;
    private String reviewerName;
    private BigDecimal actualCost;
    private String reviewerNote;
    private LocalDateTime createTime;
    private LocalDateTime reviewTime;
}
