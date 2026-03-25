package com.example.redisintermediateproject.geospatial;

import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import static org.springframework.data.redis.domain.geo.GeoReference.fromCoordinate;

@Service
@RequiredArgsConstructor
public class CafeService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String GEOSPATIAL_KEY = "cafe";

    public void addCafe(AddCafeRequestDto addCafeRequestDto) {
        // GEOADD [key] [위도] [경도] member
        redisTemplate.opsForGeo()
                .add(GEOSPATIAL_KEY,
                        new Point(addCafeRequestDto.getLongitude(), addCafeRequestDto.getLatitude()),
                        addCafeRequestDto.getName()
                );
    }

    public List<Object> findCafesNearby(double longitude, double latitude, double distanceKm) {
        RedisGeoCommands.GeoSearchCommandArgs args = RedisGeoCommands.GeoSearchCommandArgs
                .newGeoSearchArgs() // GEOSEARCH 에 들어가는 파라미터정보(args) 이다.
                .includeDistance() // WITHDIST 를 의미
                .sortAscending(); // ASC 를 의미 (=가까운 순으로 조회하도록)

        // GEOSEARCH [key] FROMLONLAT [경도] [위도] BYRADIUS [거리(반경)] [단위] ASC WITHDIST
        return redisTemplate.opsForGeo().search(
                GEOSPATIAL_KEY,
                fromCoordinate(new Point(longitude, latitude)),
                new Distance(distanceKm, Metrics.KILOMETERS),
                args
        ).getContent().stream().map(geoResult -> new CafeDistance(
                geoResult.getContent().getName(),
                geoResult.getDistance().getValue())
        ).collect(Collectors.toList());
    }
    
}
