package com.r304.carrental.service;

public interface StaffAccountService {

    void syncStaffForStore(Long storeId, boolean isNewStore, String staffUsername, String staffPassword);
}
