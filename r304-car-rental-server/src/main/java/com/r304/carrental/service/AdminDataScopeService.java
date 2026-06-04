package com.r304.carrental.service;

import com.r304.carrental.domain.dto.AdminDataScope;

public interface AdminDataScopeService {
    AdminDataScope resolveScope(Long adminUserId);
}
