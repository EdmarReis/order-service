package org.order.adapters.out.redis;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Component
public class IdempotencyAdapter {
    private final StringRedisTemplate redisTemplate;

    public IdempotencyAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean lockTransaction(String idempotencyKey) {
        Boolean isNew = redisTemplate.opsForValue()
                .setIfAbsent("idempotency:" + idempotencyKey, "PROCESSING", Duration.ofHours(24));
        return Boolean.TRUE.equals(isNew);
    }
}
