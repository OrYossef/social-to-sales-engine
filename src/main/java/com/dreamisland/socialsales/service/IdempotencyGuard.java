package com.dreamisland.socialsales.service;

import com.dreamisland.socialsales.config.IngestionProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * First idempotency layer: a Redis key per external event id with a TTL. It drops most duplicate
 * deliveries before they reach Postgres. If Redis is unavailable the guard lets the event through and
 * the UNIQUE constraint in Postgres decides. See docs/decisions/001.
 */
@Component
public class IdempotencyGuard {

    private static final Logger log = LoggerFactory.getLogger(IdempotencyGuard.class);
    private static final String KEY_PREFIX = "idem:meta:";

    private final StringRedisTemplate redis;
    private final IngestionProperties properties;

    public IdempotencyGuard(StringRedisTemplate redis, IngestionProperties properties) {
        this.redis = redis;
        this.properties = properties;
    }

    /** @return true if this is the first time the id is seen within the TTL */
    public boolean firstSeen(String externalEventId) {
        try {
            Boolean set = redis.opsForValue().setIfAbsent(KEY_PREFIX + externalEventId, "1", properties.idempotencyTtl());
            return !Boolean.FALSE.equals(set);
        } catch (RuntimeException e) {
            log.warn("Redis idempotency check failed, falling back to the database constraint: {}", e.toString());
            return true;
        }
    }
}
