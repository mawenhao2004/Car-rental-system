package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.domain.dto.AdminDataScope;
import com.r304.carrental.domain.entity.AeUser;
import com.r304.carrental.repository.AeUserRepository;
import com.r304.carrental.service.AdminDataScopeService;
import org.springframework.stereotype.Service;

@Service
public class AdminDataScopeServiceImpl implements AdminDataScopeService {

    private final AeUserRepository aeUserRepository;

    public AdminDataScopeServiceImpl(AeUserRepository aeUserRepository) {
        this.aeUserRepository = aeUserRepository;
    }

    @Override
    public AdminDataScope resolveScope(Long adminUserId) {
        if (adminUserId == null) {
            throw new BusinessException("管理员会话失效，请重新登录");
        }
        AeUser admin = aeUserRepository.findActiveAdminById(adminUserId)
                .orElseThrow(() -> new BusinessException("管理员账号不存在或已禁用"));
        String adminType = normalizeAdminType(admin.getAdminType());
        if ("SYSTEM".equals(adminType)) {
            return AdminDataScope.system(adminUserId);
        }
        if (admin.getStoreId() == null) {
            throw new BusinessException("门店管理员未绑定门店，请联系系统管理员");
        }
        return AdminDataScope.store(adminUserId, admin.getStoreId());
    }

    private String normalizeAdminType(String adminType) {
        if (adminType == null || adminType.isBlank()) {
            return "SYSTEM";
        }
        return adminType.trim().toUpperCase();
    }
}
