package com.r304.carrental.service;

import com.r304.carrental.domain.dto.UserSession;
import com.r304.carrental.domain.entity.AeUser;
import java.time.Instant;
import java.util.Optional;

public interface UserAuthService {

    String issueToken(AeUser user);

    Instant tokenExpiresAt(AeUser user);

    void logout(String token);

    Optional<UserSession> resolveSession(String bearerToken, String requiredRole);

    void touchSession(Long userId);
}
