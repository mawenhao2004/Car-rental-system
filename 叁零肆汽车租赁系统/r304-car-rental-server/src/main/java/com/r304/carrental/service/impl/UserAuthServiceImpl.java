package com.r304.carrental.service.impl;

import com.r304.carrental.domain.dto.UserSession;
import com.r304.carrental.domain.entity.AeUser;
import com.r304.carrental.repository.AeUserRepository;
import com.r304.carrental.service.UserAuthService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAuthServiceImpl implements UserAuthService {

    /** 令牌绝对有效期（天） */
    private static final int TOKEN_TTL_DAYS = 90;
    /** 未活动超过该天数则视为会话失效 */
    private static final int IDLE_TTL_DAYS = 30;

    private final AeUserRepository aeUserRepository;

    public UserAuthServiceImpl(AeUserRepository aeUserRepository) {
        this.aeUserRepository = aeUserRepository;
    }

    @Override
    @Transactional
    public String issueToken(AeUser user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(TOKEN_TTL_DAYS);
        aeUserRepository.updateLoginToken(user.getId(), token, expiresAt, LocalDateTime.now());
        return token;
    }

    @Override
    public Instant tokenExpiresAt(AeUser user) {
        return LocalDateTime.now().plusDays(TOKEN_TTL_DAYS).atZone(ZoneId.systemDefault()).toInstant();
    }

    @Override
    @Transactional
    public void logout(String token) {
        aeUserRepository.findByValidToken(token).ifPresent(u -> aeUserRepository.clearLoginToken(u.getId()));
    }

    @Override
    @Transactional
    public Optional<UserSession> resolveSession(String bearerToken, String requiredRole) {
        if (bearerToken == null || bearerToken.isBlank()) {
            return Optional.empty();
        }
        Optional<AeUser> userOpt = aeUserRepository.findByValidToken(bearerToken.trim());
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        AeUser user = userOpt.get();
        if (requiredRole != null && !requiredRole.equals(user.getRole())) {
            return Optional.empty();
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            return Optional.empty();
        }
        if (isIdleExpired(user.getLastActiveTime())) {
            aeUserRepository.clearLoginToken(user.getId());
            return Optional.empty();
        }
        aeUserRepository.touchLastActiveTime(user.getId());
        return Optional.of(toSession(user));
    }

    @Override
    @Transactional
    public void touchSession(Long userId) {
        aeUserRepository.touchLastActiveTime(userId);
    }

    private static boolean isIdleExpired(LocalDateTime lastActiveTime) {
        if (lastActiveTime == null) {
            return false;
        }
        return lastActiveTime.isBefore(LocalDateTime.now().minusDays(IDLE_TTL_DAYS));
    }

    private static UserSession toSession(AeUser user) {
        return new UserSession(
                user.getId(),
                user.getRole(),
                user.getAdminType(),
                user.getStoreId(),
                user.getPhone(),
                user.getNickname()
        );
    }
}
