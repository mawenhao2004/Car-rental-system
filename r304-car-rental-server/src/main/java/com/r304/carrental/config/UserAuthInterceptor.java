package com.r304.carrental.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.domain.dto.UserSession;
import com.r304.carrental.service.UserAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;

public class UserAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_USER_SESSION = "r304UserSession";

    private final UserAuthService userAuthService;
    private final ObjectMapper objectMapper;
    private final String requiredRole;
    private final String unauthorizedMessage;

    public UserAuthInterceptor(UserAuthService userAuthService,
                               ObjectMapper objectMapper,
                               String requiredRole,
                               String unauthorizedMessage) {
        this.userAuthService = userAuthService;
        this.objectMapper = objectMapper;
        this.requiredRole = requiredRole;
        this.unauthorizedMessage = unauthorizedMessage;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = extractBearerToken(request);
        Optional<UserSession> session = userAuthService.resolveSession(token, requiredRole);
        if (session.isEmpty()) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            String body = objectMapper.writeValueAsString(ApiResponse.fail(unauthorizedMessage));
            response.getWriter().write(body);
            return false;
        }
        request.setAttribute(ATTR_USER_SESSION, session.get());
        return true;
    }

    static String extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || header.isBlank()) {
            return null;
        }
        String h = header.trim();
        if (h.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return h.substring(7).trim();
        }
        return h;
    }
}
