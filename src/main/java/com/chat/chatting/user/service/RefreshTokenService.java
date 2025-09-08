package com.chat.chatting.user.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RefreshTokenService {
    private final String PREFIX = "refresh:";
    @Autowired
    private StringRedisTemplate redis;

    // 해시 저장(서버엔 평문 미보관)
    public void store(String username, String jti, String hashed, Duration ttl) {
        String key = PREFIX + username + ":" + jti;
        ValueOperations<String, String> ops = redis.opsForValue();
        ops.set(key, hashed, ttl);
    }
    public boolean matchAndConsume(String username, String jti, String candidateHashed) {
        String key = PREFIX + username + ":" + jti;
        String saved = redis.opsForValue().get(key);
        if (saved != null && saved.equals(candidateHashed)) {
            redis.delete(key); // 1회용
            return true;
        }
        return false; // 재사용/위조 감지
    }
}
