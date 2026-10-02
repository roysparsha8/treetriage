package org.microservicemanagement.treetriage.component;

import org.microservicemanagement.treetriage.model.SystemTelemetry;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class TelemetryEventPublisher {
    private final Sinks.Many<SystemTelemetry> telemetrySink = Sinks.many().multicast().onBackpressureBuffer();

    public TelemetryEventPublisher() {}

    public void publish(SystemTelemetry systemTelemetry) {
        telemetrySink.tryEmitNext(systemTelemetry);
    }

    public Flux<SystemTelemetry> getSystemTelemetryStream() {
        return telemetrySink.asFlux();
    }
}
