package com.r304.carrental.domain.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminDispatchRequestItemView {
    private Long id;
    private Long storeId;
    private String storeName;
    private Long requesterAdminId;
    private String requesterName;
    private String targetModelName;
    private Integer desiredCount;
    private Integer urgencyLevel;
    private String reason;
    private String status;
    private Long reviewerAdminId;
    private String reviewerName;
    private Long vehicleId;
    private String vehicleNo;
    private String plateNo;
    private String reviewerNote;
    private LocalDateTime createTime;
    private LocalDateTime reviewTime;
}
