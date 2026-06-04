package com.r304.carrental.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.domain.dto.StaffSession;
import com.r304.carrental.service.StaffAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class StaffAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_STAFF_SESSION = "r304StaffSession";

    private final StaffAuthService staffAuthService;
    private final ObjectMapper objectMapper;

    public StaffAuthInterceptor(StaffAuthService staffAuthService, ObjectMapper objectMapper) {
        this.staffAuthService = staffAuthService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = extractBearerToken(request);
        Optional<StaffSession> session = staffAuthService.resolveSession(token);
        if (session.isEmpty()) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            String body = objectMapper.writeValueAsString(ApiResponse.fail("店员未登录或登录已过期，请重新登录"));
            response.getWriter().write(body);
            return false;
        }
        request.setAttribute(ATTR_STAFF_SESSION, session.get());
        return true;
    }

    private static String extractBearerToken(HttpServletRequest request) {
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
