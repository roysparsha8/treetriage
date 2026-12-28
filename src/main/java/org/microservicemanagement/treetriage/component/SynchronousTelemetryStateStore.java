package org.microservicemanagement.treetriage.component;

import jakarta.annotation.Nullable;
import org.microservicemanagement.treetriage.data.batch.SystemTelemetry;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;

@Component
public class SynchronousTelemetryStateStore {
    private final ReactiveRedisTemplate<String, SystemTelemetry> redisTemplate;

    public SynchronousTelemetryStateStore(ReactiveRedisTemplate<String, SystemTelemetry> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void addQueue(String key, SystemTelemetry systemTelemetry) {
        redisTemplate.opsForList().leftPush(key, systemTelemetry).block();
    }

    public void maintainQueueSize(String key, Long len) {
        while(true) {
            Long l = Objects.requireNonNullElse(redisTemplate.opsForList().size(key).block(), 0L);
            if(l > len) {
                redisTemplate.opsForList().rightPop(key).block();
            } else {
                break;
            }
        }
    }

    @Nullable
    public SystemTelemetry getSystemTelemetryAtIndex(String key, int index) {
        return redisTemplate.opsForList().index(key, index).block();
    }
}
