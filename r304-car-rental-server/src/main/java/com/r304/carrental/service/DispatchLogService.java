package com.r304.carrental.service;

import com.r304.carrental.domain.dto.DispatchLogCreateRequest;
import com.r304.carrental.domain.dto.DispatchLogItemView;
import java.util.List;

public interface DispatchLogService {
    List<DispatchLogItemView> listStoreLogs(Long storeId, int limit);

    void appendLog(Long storeId, Long staffId, DispatchLogCreateRequest request);
}
