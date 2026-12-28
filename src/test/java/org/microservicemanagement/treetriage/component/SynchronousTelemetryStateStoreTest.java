package org.microservicemanagement.treetriage.component;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.data.batch.SystemTelemetry;
import org.microservicemanagement.treetriage.enums.Environment;
import org.springframework.data.redis.core.ReactiveListOperations;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SynchronousTelemetryStateStoreTest {

    @SuppressWarnings("unchecked")
    @Test
    void addQueueMaintainSizeAndGetAtIndex() {
        ReactiveRedisTemplate<String, SystemTelemetry> redisTemplate = mock(ReactiveRedisTemplate.class);
        ReactiveListOperations<String, SystemTelemetry> listOps = mock(ReactiveListOperations.class);
        when(redisTemplate.opsForList()).thenReturn(listOps);

        SystemTelemetry telemetry = new SystemTelemetry(
                1L, Instant.now(), Instant.now(), "svc", Environment.PRODUCTION,
                10.0, 100L, 0.0, 20.0, 1L, 0L, 5L
        );

        when(listOps.leftPush("svc:production", telemetry)).thenReturn(Mono.just(1L));
        when(listOps.size("svc:production")).thenReturn(Mono.just(3L), Mono.just(2L));
        when(listOps.rightPop("svc:production")).thenReturn(Mono.just(telemetry));
        when(listOps.index("svc:production", 0)).thenReturn(Mono.just(telemetry));
        when(listOps.index("svc:production", 1)).thenReturn(Mono.empty());

        SynchronousTelemetryStateStore store = new SynchronousTelemetryStateStore(redisTemplate);
        store.addQueue("svc:production", telemetry);
        verify(listOps).leftPush("svc:production", telemetry);

        store.maintainQueueSize("svc:production", 2L);
        verify(listOps, times(1)).rightPop("svc:production");

        assertThat(store.getSystemTelemetryAtIndex("svc:production", 0)).isEqualTo(telemetry);
        assertThat(store.getSystemTelemetryAtIndex("svc:production", 1)).isNull();
    }
}
