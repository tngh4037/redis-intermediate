package com.example.redisintermediateproject.like;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
//@Component
@RequiredArgsConstructor
public class LikeScheduler {

    private final RedisTemplate<String, String> redisTemplate;
    private final LikeRepository likeRepository;

    // 1초마다 실행 (실무에서는 데이터 양에 따라 조절)
    @Scheduled(fixedDelay = 1000)
    public void saveLikesToDb() {
        // 1. Redis에서 데이터를 1000개 꺼내오기
        // (큐에 있는 데이터를 하나씩 꺼내서 리스트에 담기)
        List<Like> likesToSave = new ArrayList<>();
        while (true) {
            // like_queue라는 List에서 왼쪽(첫 부분)에서 데이터를 꺼내온다.
            // Redis 명령어에서 'LPOP like_queue'와 동일하게 작동한다.
            String value = redisTemplate.opsForList().leftPop("like_queue");
            if (value == null) break;

            String[] split = value.split(":");
            Long userId = Long.parseLong(split[0]);
            Long postId = Long.parseLong(split[1]);

            likesToSave.add(new Like(userId, postId));

            if (likesToSave.size() >= 1000) break;
        }

        likeRepository.saveAll(likesToSave);
        log.info("DB 저장 완료: {} 건", likesToSave.size());
    }

}
