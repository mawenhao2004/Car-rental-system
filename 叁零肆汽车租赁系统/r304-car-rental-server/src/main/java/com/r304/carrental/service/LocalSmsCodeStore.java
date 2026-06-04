package com.r304.carrental.service;

import com.r304.carrental.common.exception.BusinessException;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Single-node in-memory SMS code store for local / demo use.
 * Not shared across JVM restarts or horizontal scaling; use Redis in production.
 */
@Component
public class LocalSmsCodeStore {

    private static final int MAX_VERIFY_ATTEMPTS = 5;

    private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<>();

    public void save(String key, String code, long ttlMs) {
        long expiresAt = System.currentTimeMillis() + ttlMs;
        entries.put(key, new Entry(code, expiresAt, 0));
    }

    public void verifyAndConsume(String key, String inputCode) {
        long now = System.currentTimeMillis();
        Entry entry = entries.get(key);
        if (entry == null || now > entry.expiresAt) {
            entries.remove(key);
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!entry.code.equals(inputCode.trim())) {
            int attempts = entry.failedAttempts + 1;
            if (attempts >= MAX_VERIFY_ATTEMPTS) {
                entries.remove(key);
                throw new BusinessException("验证码错误次数过多，请重新获取");
            }
            entries.put(key, entry.withFailedAttempts(attempts));
            throw new BusinessException("验证码不正确");
        }
        entries.remove(key);
    }

    @Scheduled(fixedRate = 60_000)
    public void purgeExpired() {
        long now = System.currentTimeMillis();
        entries.entrySet().removeIf(e -> e.getValue().expiresAt < now);
    }

    private record Entry(String code, long expiresAt, int failedAttempts) {
        Entry withFailedAttempts(int attempts) {
            return new Entry(code, expiresAt, attempts);
        }
    }
}
