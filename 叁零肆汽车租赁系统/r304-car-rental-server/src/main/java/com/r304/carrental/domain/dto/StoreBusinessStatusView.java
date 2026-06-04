package com.r304.carrental.domain.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class StoreBusinessStatusView {
    private Long storeId;
    private Integer status;
    private LocalDateTime businessStartTime;
    private LocalDateTime businessPauseTime;
    private LocalDateTime lastBusinessActionTime;
}
