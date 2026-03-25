package com.example.redisintermediateproject.stock;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class StockLockService {

    private final RedisTemplate<String, String> redisTemplate;
    private final StockService stockService;

    public void decrease(Long id) throws InterruptedException {
        String key = "stock_lock:" + id;

        while (!tryLock(key)) { // 획득 못했으면 바로 false
            Thread.sleep(100);
        }

        try {
            stockService.decrease(id);
        } finally {
            redisTemplate.delete(key);
        }
    }

    private boolean tryLock(String key) { // 획득후 3초까지 유효 ( 그 뒤 자동 삭제 )
        return redisTemplate
                .opsForValue()
                .setIfAbsent(key, "lock", Duration.ofMillis(3_000)); // 만료시간 설정 가능
    }

}
