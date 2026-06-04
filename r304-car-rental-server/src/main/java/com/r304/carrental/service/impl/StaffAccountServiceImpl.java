package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.repository.AeStaffRepository;
import com.r304.carrental.service.StaffAccountService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffAccountServiceImpl implements StaffAccountService {

    private final AeStaffRepository aeStaffRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffAccountServiceImpl(AeStaffRepository aeStaffRepository, PasswordEncoder passwordEncoder) {
        this.aeStaffRepository = aeStaffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void syncStaffForStore(Long storeId, boolean isNewStore, String staffUsername, String staffPassword) {
        if (staffUsername == null || staffUsername.isBlank()) {
            aeStaffRepository.deleteByStoreId(storeId);
            return;
        }
        String username = staffUsername.trim();
        if (aeStaffRepository.existsUsernameForOtherStore(username, storeId)) {
            throw new BusinessException("店员登录账号已被其他门店占用: " + username);
        }
        boolean hasPassword = staffPassword != null && !staffPassword.isBlank();
        if (isNewStore && !hasPassword) {
            throw new BusinessException("新增门店请填写店员初始密码");
        }
        if (!isNewStore && !hasPassword) {
            int updated = aeStaffRepository.updateUsername(storeId, username);
            if (updated == 0) {
                throw new BusinessException("该门店尚未分配店员，请同时填写店员账号与初始密码");
            }
            return;
        }
        String hash = passwordEncoder.encode(staffPassword.trim());
        aeStaffRepository.deleteByStoreId(storeId);
        aeStaffRepository.insert(storeId, username, hash);
    }
}
