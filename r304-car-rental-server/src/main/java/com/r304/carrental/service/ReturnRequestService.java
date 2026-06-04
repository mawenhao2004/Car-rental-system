package com.r304.carrental.service;

import com.r304.carrental.domain.dto.ReturnRequestCreateRequest;
import com.r304.carrental.domain.dto.ReturnRequestItemView;
import com.r304.carrental.domain.dto.ReturnRequestProcessRequest;
import java.util.List;

public interface ReturnRequestService {
    Long createTenantRequest(Long orderId, Long userId, ReturnRequestCreateRequest request);

    List<ReturnRequestItemView> listTenantRequests(Long userId);

    List<ReturnRequestItemView> listStaffRequests(Long storeId);

    void processByStaff(Long requestId, Long staffId, Long staffStoreId, ReturnRequestProcessRequest request);

    List<ReturnRequestItemView> listAdminRequests(Long scopedStoreId);
}
