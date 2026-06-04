package com.r304.carrental.domain.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ReturnRequestItemView {
    private Long id;
    private Long orderId;
    private String orderNo;
    private String orderStatus;
    private Long vehicleId;
    private String vehicleName;
    private String plateNo;
    private Long userId;
    private String customerPhone;
    private Long pickupStoreId;
    private String pickupStoreName;
    private Long targetStoreId;
    private String targetStoreName;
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
