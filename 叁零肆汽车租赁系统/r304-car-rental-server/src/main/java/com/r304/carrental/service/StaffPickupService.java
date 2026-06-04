package com.r304.carrental.service;

import com.r304.carrental.domain.dto.StaffPickupOrderView;
import java.util.List;

public interface StaffPickupService {
    List<StaffPickupOrderView> listWaitPickupOrders(Long staffStoreId);

    void confirmPickup(Long orderId, Long staffStoreId);
}
