package com.r304.carrental.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AeStore {
    private Long id;
    private String storeName;
    private String contactName;
    private String contactPhone;
    private String province;
    private String city;
    private String district;
    private String address;
    private BigDecimal lng;
    private BigDecimal lat;
    private Integer status;
    private LocalDateTime closedAt;
    private String closeReason;
}
