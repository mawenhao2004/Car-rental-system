package com.r304.carrental.service;

import com.r304.carrental.domain.dto.ReturnSettlementRequest;
import com.r304.carrental.domain.dto.ReturnSettlementResult;
import com.r304.carrental.domain.dto.StaffSettlementItemView;
import com.r304.carrental.domain.dto.StaffSettlementSubmitRequest;
import java.util.List;

public interface SettlementService {
    ReturnSettlementResult settleReturnOrder(Long orderId, ReturnSettlementRequest request);

    List<StaffSettlementItemView> listStaffPendingSettlements(Long staffStoreId);

    ReturnSettlementResult submitStaffSettlement(Long orderId, Long staffStoreId, Long staffId, StaffSettlementSubmitRequest request);

    void payTenantPenalty(Long orderId, Long userId, String paymentMethod);

    void finalizeStaffSettlement(Long orderId, Long staffStoreId);
}
