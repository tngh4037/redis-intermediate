package com.example.redisintermediateproject.dau;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DailyActiveUserService {

  private final DailyActiveUserRepository dailyActiveUserRepository;
  private final RedisTemplate<String, String> redisTemplate;

  @Transactional
  public void recordActiveUser(Long userId) {
    LocalDate today = LocalDate.now();
    // 이미 활동 기록이 있는 유저라면 저장하지 않는다.
    if (!dailyActiveUserRepository.existsByUserIdAndActiveDate(userId, today)) {
      // 활동 기록 저장
      dailyActiveUserRepository.save(new DailyActiveUser(userId, today));
    }
  }

  @Transactional(readOnly = true)
  public long getDau(LocalDate date) {
    // 특정 날짜의 DAU를 SQL문의 COUNT를 활용해 계산
    return dailyActiveUserRepository.countByActiveDate(date);
  }

  public void recordActiveUserWithRedis(Long userId) {
    LocalDate today = LocalDate.now();
    String key = "dau:" + today.toString(); // dau:YYYY-MM-DD

    // Redis에 userId를 Set 자료구조로 저장
    // Redis 명령어의 'SADD [key] [value]' 와 동일하다.
    // redisTemplate.opsForSet().add(key, userId.toString());

    // Redis 명령어의 'SETBIT [key] [offset] [value]' 와 동일하다.
    redisTemplate.opsForValue().setBit(key, userId, true);
  }

  public long getDauWithRedis(LocalDate date) {
    String key = "dau:" + date.toString();
    // Redis에 저장된 Set을 활용하여 DAU를 계산
    // Redis 명령어의 'SCARD [key]' 와 동일하다.
    // return redisTemplate.opsForSet().size(key);

    // Redis 명령어의 'BITCOUNT [key]' 와 동일하다.
    return redisTemplate.execute(
            (RedisCallback<Long>) (connection) -> connection.bitCount(key.getBytes())
    );
  }

}
