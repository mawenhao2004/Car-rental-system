package com.r304.carrental.service;

import com.r304.carrental.common.exception.RateLimitExceededException;
import com.r304.carrental.config.RateLimitProperties;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {

    private final RateLimitProperties properties;
    private final ConcurrentHashMap<String, Deque<Long>> windows = new ConcurrentHashMap<>();

    public RateLimitService(RateLimitProperties properties) {
        this.properties = properties;
    }

    public void check(String bucketKey, int maxAttempts, int windowSeconds) {
        if (!properties.isEnabled() || maxAttempts <= 0 || windowSeconds <= 0) {
            return;
        }
        long now = System.currentTimeMillis();
        long windowStart = now - windowSeconds * 1000L;
        Deque<Long> deque = windows.computeIfAbsent(bucketKey, key -> new ArrayDeque<>());
        synchronized (deque) {
            while (!deque.isEmpty() && deque.peekFirst() < windowStart) {
                deque.pollFirst();
            }
            if (deque.size() >= maxAttempts) {
                throw new RateLimitExceededException("操作过于频繁，请 " + windowSeconds + " 秒后再试");
            }
            deque.addLast(now);
        }
    }

    public static String clientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String first = forwarded.split(",")[0].trim();
            if (!first.isEmpty()) {
                return first;
            }
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }

    public void checkAuthLogin(HttpServletRequest request, String phone) {
        RateLimitProperties.Auth auth = properties.getAuth();
        String ip = clientIp(request);
        check("auth:login:ip:" + ip, auth.getLoginPerIpPerMinute(), 60);
        if (phone != null && !phone.isBlank()) {
            check("auth:login:phone:" + phone.trim(), auth.getLoginPerPhonePerMinute(), 60);
        }
    }

    public void checkAuthSms(HttpServletRequest request, String phone) {
        RateLimitProperties.Auth auth = properties.getAuth();
        String ip = clientIp(request);
        check("auth:sms:ip:" + ip, auth.getSmsPerIpPerMinute(), 60);
        if (phone != null && !phone.isBlank()) {
            check("auth:sms:phone:" + phone.trim(), auth.getSmsPerPhonePerHour(), 3600);
        }
    }

    public void checkAuthRegister(HttpServletRequest request) {
        check("auth:register:ip:" + clientIp(request), properties.getAuth().getRegisterPerIpPerMinute(), 60);
    }

    public void checkAuthReset(HttpServletRequest request) {
        check("auth:reset:ip:" + clientIp(request), properties.getAuth().getResetPerIpPerMinute(), 60);
    }

    public void checkAuthPhoneExists(HttpServletRequest request) {
        check("auth:phone-exists:ip:" + clientIp(request), properties.getAuth().getPhoneExistsPerIpPerMinute(), 60);
    }
}
