package com.billing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final StringRedisTemplate redisTemplate;

    @Value("${billing.idempotency.ttl-seconds:86400}")
    private long ttlSeconds;

    private static final String PREFIX = "idempotency:";

    /**
     * Attempts to claim an idempotency key. Returns true if this is a new request.
     */
    public boolean tryAcquire(String key) {
        Boolean set = redisTemplate.opsForValue()
                .setIfAbsent(PREFIX + key, "PROCESSING", Duration.ofSeconds(ttlSeconds));
        return Boolean.TRUE.equals(set);
    }

    public Optional<String> getResult(String key) {
        return Optional.ofNullable(redisTemplate.opsForValue().get(PREFIX + key));
    }

    public void storeResult(String key, String result) {
        redisTemplate.opsForValue().set(PREFIX + key, result, Duration.ofSeconds(ttlSeconds));
    }

    public void release(String key) {
        redisTemplate.delete(PREFIX + key);
    }
}
