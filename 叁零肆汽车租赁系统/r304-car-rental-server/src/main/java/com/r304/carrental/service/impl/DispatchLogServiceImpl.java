package com.r304.carrental.service.impl;

import com.r304.carrental.domain.dto.DispatchLogCreateRequest;
import com.r304.carrental.domain.dto.DispatchLogItemView;
import com.r304.carrental.repository.AeDispatchLogRepository;
import com.r304.carrental.service.DispatchLogService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DispatchLogServiceImpl implements DispatchLogService {

    private final AeDispatchLogRepository aeDispatchLogRepository;

    public DispatchLogServiceImpl(AeDispatchLogRepository aeDispatchLogRepository) {
        this.aeDispatchLogRepository = aeDispatchLogRepository;
    }

    @Override
    public List<DispatchLogItemView> listStoreLogs(Long storeId, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 200);
        return aeDispatchLogRepository.listByStoreId(storeId, safeLimit);
    }

    @Override
    public void appendLog(Long storeId, Long staffId, DispatchLogCreateRequest request) {
        aeDispatchLogRepository.insert(storeId, staffId, request);
    }
}
