package com.r304.carrental.domain.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminStoreBusinessLogItemView {
    private Long id;
    private Long storeId;
    private Long staffId;
    private String staffUsername;
    private String action;
    private LocalDateTime actionTime;
}
