package com.example.redisintermediateproject.ratelimiter;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class RateLimiter {
    private static final long RATE_LIMIT_TIME_MS = 10_000; // 10초
    private static final long MAX_REQUESTS = 5;

    private final RedisTemplate<String, String> redisTemplate;

    public RateLimiter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean allow(String userId) {
        long now = System.currentTimeMillis();

        String redisKey = "rate_limit:" + userId;

        String requestId = UUID.randomUUID().toString();

        redisTemplate
                .opsForZSet()
                .removeRangeByScore(redisKey, 0, now - RATE_LIMIT_TIME_MS); // 10초전까지만 member에 남겨두기 위함

        redisTemplate
                .opsForZSet()
                .add(redisKey, requestId, now); // 현재 요청 저장

        Long count = redisTemplate
                .opsForZSet()
                .size(redisKey);

        redisTemplate.expire(
                redisKey,
                10_000,
                TimeUnit.MILLISECONDS
        ); // 해당 key 자체를 10초만 남겨둠

        return count <= MAX_REQUESTS;
    }

}
