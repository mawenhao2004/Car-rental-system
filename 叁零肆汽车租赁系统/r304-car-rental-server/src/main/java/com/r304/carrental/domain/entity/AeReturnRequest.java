package com.r304.carrental.domain.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AeReturnRequest {
    private Long id;
    private Long orderId;
    private Long vehicleId;
    private Long userId;
    private Long pickupStoreId;
    private Long targetStoreId;
    private String returnType;
    private String desiredCity;
    private String desiredAddress;
    private String status;
    private String tenantRemark;
    private String staffRemark;
    private String progressLog;
    private Long aStaffId;
    private Long bStaffId;
    private LocalDateTime completedTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
