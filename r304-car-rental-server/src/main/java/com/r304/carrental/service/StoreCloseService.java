package com.r304.carrental.service;

import com.r304.carrental.domain.dto.AdminDataScope;
import com.r304.carrental.domain.dto.AdminStoreClosePreviewView;
import com.r304.carrental.domain.dto.AdminStoreCloseRequest;

public interface StoreCloseService {

    AdminStoreClosePreviewView previewClose(Long storeId, AdminDataScope scope);

    void closeStore(Long storeId, AdminStoreCloseRequest request, AdminDataScope scope);

    void reopenStore(Long storeId, AdminDataScope scope);
}
