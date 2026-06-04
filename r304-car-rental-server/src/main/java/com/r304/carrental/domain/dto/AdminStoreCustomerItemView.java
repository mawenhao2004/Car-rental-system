package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminStoreCustomerItemView {
    private Long userId;
    private String phone;
    private String nickname;
    private Integer realNameStatus;
    private Integer status;
    private Integer orderCount;
    private Integer activeOrderCount;
    private BigDecimal totalPaidAmount;
    private String latestOrderNo;
    private String latestOrderStatus;
    private LocalDateTime latestOrderTime;
}
