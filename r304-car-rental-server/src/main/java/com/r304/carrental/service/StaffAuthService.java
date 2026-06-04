package com.r304.carrental.service;

import com.r304.carrental.domain.dto.StaffLoginView;
import com.r304.carrental.domain.dto.StaffSession;
import java.util.Optional;

public interface StaffAuthService {

    StaffLoginView login(String username, String password);

    void logout(String token);

    Optional<StaffSession> resolveSession(String bearerToken);
}
