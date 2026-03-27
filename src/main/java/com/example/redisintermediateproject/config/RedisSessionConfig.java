package com.example.redisintermediateproject.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

@Configuration
@EnableRedisHttpSession // Spring Boot 3.x 부터는 직접 세션 설정 커스터마이징 할 때 제외하고는 없어도 됨. ( 라이브러리 추가시, Boot가 자동 설정으로 Redis 세션 활성화함 )
public class RedisSessionConfig {
}

// [ 직접 세션 설정 커스터마이징 할 때 예시 ]
// 1) 세션 유지 시간(custom timeout) 변경 : @EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800) // 30분
//  ㄴ 기본은 1800초
// 2) 세션 키, namespace 변경 : @EnableRedisHttpSession(redisNamespace = "myapp:sessions")
//  ㄴ Redis에 저장되는 키 접두어 바꾸고 싶을 때
// 3) 다른 RedisTemplate/Serializer 사용
//  @Bean
//  public RedisSerializer<Object> springSessionDefaultRedisSerializer() {
//      return new GenericJackson2JsonRedisSerializer();
//  }
//  ㄴ 기본 직렬화 방식(JDK 직렬화) 대신 JSON 직렬화 쓰고 싶을 때