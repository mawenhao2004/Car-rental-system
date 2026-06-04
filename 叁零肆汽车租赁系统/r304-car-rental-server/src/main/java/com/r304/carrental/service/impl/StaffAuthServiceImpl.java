package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.domain.dto.StaffLoginView;
import com.r304.carrental.domain.dto.StaffSession;
import com.r304.carrental.domain.enums.StoreStatus;
import com.r304.carrental.domain.entity.AeStaff;
import com.r304.carrental.domain.entity.AeStore;
import com.r304.carrental.repository.AeStaffRepository;
import com.r304.carrental.repository.AeStoreRepository;
import com.r304.carrental.service.StaffAuthService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffAuthServiceImpl implements StaffAuthService {

    private static final int TOKEN_TTL_DAYS = 30;

    private final AeStaffRepository aeStaffRepository;
    private final AeStoreRepository aeStoreRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffAuthServiceImpl(AeStaffRepository aeStaffRepository,
                                AeStoreRepository aeStoreRepository,
                                PasswordEncoder passwordEncoder) {
        this.aeStaffRepository = aeStaffRepository;
        this.aeStoreRepository = aeStoreRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public StaffLoginView login(String username, String password) {
        AeStaff staff = aeStaffRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("账号或密码错误"));
        if (staff.getStatus() == null || staff.getStatus() != 1) {
            throw new BusinessException("店员账号已禁用");
        }
        if (!passwordEncoder.matches(password, staff.getPasswordHash())) {
            throw new BusinessException("账号或密码错误");
        }
        AeStore store = aeStoreRepository.findById(staff.getStoreId())
                .orElseThrow(() -> new BusinessException("门店不存在"));
        if (store.getStatus() != null && store.getStatus() == StoreStatus.CLOSED) {
            throw new BusinessException("所属门店已永久关闭，无法登录");
        }
        if (store.getStatus() != null && store.getStatus() == StoreStatus.PAUSED) {
            throw new BusinessException("门店已停用，无法登录");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(TOKEN_TTL_DAYS);
        aeStaffRepository.updateToken(staff.getId(), token, expiresAt);
        Instant expiresInstant = expiresAt.atZone(ZoneId.systemDefault()).toInstant();
        return new StaffLoginView(token, store.getId(), store.getStoreName(), staff.getUsername(), expiresInstant);
    }

    @Override
    @Transactional
    public void logout(String token) {
        Optional<AeStaff> staff = aeStaffRepository.findByValidToken(token);
        staff.ifPresent(s -> aeStaffRepository.clearToken(s.getId()));
    }

    @Override
    public Optional<StaffSession> resolveSession(String bearerToken) {
        if (bearerToken == null || bearerToken.isBlank()) {
            return Optional.empty();
        }
        return aeStaffRepository.findByValidToken(bearerToken.trim())
                .map(s -> new StaffSession(s.getId(), s.getStoreId(), s.getUsername()));
    }
}
