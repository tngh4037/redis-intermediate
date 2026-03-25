package com.example.redisintermediateproject.geospatial;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CafeDistance {
    private String name;
    private double distance; // 내가 요청한 거리(위도, 경도)로부터 떨어진 카페의 거리
}
