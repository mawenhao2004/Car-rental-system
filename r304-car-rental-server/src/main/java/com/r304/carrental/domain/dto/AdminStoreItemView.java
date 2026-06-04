package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminStoreItemView {
    private Long id;
    private String storeName;
    private String contactName;
    private String contactPhone;
    private String city;
    private String address;
    private BigDecimal lng;
    private BigDecimal lat;
    private Integer status;
    private LocalDateTime closedAt;
    private String closeReason;
    private String staffUsername;
    private LocalDateTime businessStartTime;
    private LocalDateTime businessPauseTime;
    private LocalDateTime lastBusinessActionTime;
}
