package com.BankingApplication.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepository {

    private final StringRedisTemplate redisTemplate;
    private static final String REDIS_PREFIX = "token:refresh:";

    public void saveRefreshToken(String email, String token, long durationInMs) {
        String key = REDIS_PREFIX + email;
        redisTemplate.opsForValue().set(key, token, durationInMs, TimeUnit.MILLISECONDS);
    }

    public String getRefreshToken(String email) {
        return redisTemplate.opsForValue().get(REDIS_PREFIX + email);
    }

    public void deleteRefreshToken(String email) {
        redisTemplate.delete(REDIS_PREFIX + email);
    }

}
