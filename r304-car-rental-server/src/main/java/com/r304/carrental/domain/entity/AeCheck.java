package com.r304.carrental.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AeCheck {
    private Long id;
    private Long orderId;
    private String checkType;
    private BigDecimal startMileage;
    private BigDecimal endMileage;
    private BigDecimal damageAmount;
    private String damageDesc;
    private String damageImagePath;
    private Long staffCheckerId;
    private LocalDateTime checkTime;
    private String remark;
}
