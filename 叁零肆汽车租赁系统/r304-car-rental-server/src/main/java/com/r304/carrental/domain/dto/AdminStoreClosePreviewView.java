package com.r304.carrental.domain.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class AdminStoreClosePreviewView {
    private Long storeId;
    private String storeName;
    private Integer status;
    private LocalDateTime closedAt;
    private String closeReason;
    private boolean alreadyClosed;
    private boolean canClose;
    private List<String> blockers = new ArrayList<>();
    private int activeOrderCount;
    private int rentedVehicleCount;
    private int pendingReturnCount;
    private int vehicleCount;
    private int availableVehicleCount;
    private String staffUsername;
    private Integer staffStatus;
    private List<TenantStoreOptionView> transferTargetStores = new ArrayList<>();
}
