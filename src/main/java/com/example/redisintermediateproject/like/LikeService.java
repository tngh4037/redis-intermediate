package com.example.redisintermediateproject.like;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LikeService {
    private final LikeRepository likeRepository;
    private final RedisTemplate<String, String> redisTemplate;

    public void likePostWithRedis(LikePostRequestDto likePostRequestDto) {
        // Redis에 넣을 value 값 생성
        // (원래는 데이터를 JSON으로 직렬화를 많이 하는 편이지만, 편의상 간단한 문자열 조합으로 대체)
        Long userId = likePostRequestDto.getUserId();
        Long postId = likePostRequestDto.getPostId();
        String value = userId + ":" + postId;

        // like_queue라는 List에 데이터를 오른쪽으로 Push해서 넣는다.
        // Redis 명령어에서 'RPUSH like_queue [value]'와 동일하게 작동한다.
        redisTemplate.opsForList().rightPush("like_queue", value);
    }

    public void likePost(LikePostRequestDto likePostRequestDto) {
        Long userId = likePostRequestDto.getUserId();
        Long postId = likePostRequestDto.getPostId();
        Like like = new Like(userId, postId);
        likeRepository.save(like);
    }
}
