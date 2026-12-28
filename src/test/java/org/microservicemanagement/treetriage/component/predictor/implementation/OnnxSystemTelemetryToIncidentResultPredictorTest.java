package org.microservicemanagement.treetriage.component.predictor.implementation;

import ai.onnxruntime.OnnxValue;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.component.SynchronousTelemetryStateStore;
import org.microservicemanagement.treetriage.data.batch.IncidentResult;
import org.microservicemanagement.treetriage.data.batch.SystemTelemetry;
import org.microservicemanagement.treetriage.enums.Environment;
import org.microservicemanagement.treetriage.exception.runtimeexception.OrtInvalidResultException;
import org.microservicemanagement.treetriage.exception.runtimeexception.OrtResultCreationException;
import org.springframework.core.io.ClassPathResource;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OnnxSystemTelemetryToIncidentResultPredictorTest {

    @Test
    void predictWorksWithRealOnnxModelWithAndWithoutPriorState() throws Exception {
        byte[] modelBytes = new ClassPathResource("models/MODEL_1.onnx").getContentAsByteArray();
        try (OrtEnvironment env = OrtEnvironment.getEnvironment();
             OrtSession session = env.createSession(modelBytes)) {

            SynchronousTelemetryStateStore stateStore = mock(SynchronousTelemetryStateStore.class);
            OnnxSystemTelemetryToIncidentResultPredictor predictor =
                    new OnnxSystemTelemetryToIncidentResultPredictor(env, session, stateStore);

            Instant now = Instant.parse("2026-01-01T00:01:00Z");
            SystemTelemetry current = new SystemTelemetry(
                    10L, now, now, "svc-1", Environment.PRODUCTION,
                    88.4, 4_294_967_296L, 6.2, 450.0, 98L, 14L, 342L
            );

            // No prior state
            IncidentResult resultWithoutHistory = predictor.predict(current);
            assertThat(resultWithoutHistory.systemTelemetryId()).isEqualTo(10L);
            assertThat(resultWithoutHistory.decisionTreeId()).isEqualTo(1L);
            assertThat(resultWithoutHistory.classificationResult()).isNotBlank();

            // With prior state (last & third-last)
            SystemTelemetry last = new SystemTelemetry(
                    9L, now.minusSeconds(10), now.minusSeconds(10), "svc-1", Environment.PRODUCTION,
                    70.0, 3_000_000_000L, 1.0, 100.0, 20L, 0L, 100L
            );
            SystemTelemetry thirdLast = new SystemTelemetry(
                    7L, now.minusSeconds(30), now.minusSeconds(30), "svc-1", Environment.PRODUCTION,
                    50.0, 2_000_000_000L, 0.5, 80.0, 10L, 0L, 80L
            );
            when(stateStore.getSystemTelemetryAtIndex("svc-1:production", 0)).thenReturn(last);
            when(stateStore.getSystemTelemetryAtIndex("svc-1:production", 2)).thenReturn(thirdLast);

            IncidentResult resultWithHistory = predictor.predict(current);
            assertThat(resultWithHistory.classificationResult()).isNotBlank();

            // Same timestamp (timeDeltaMs == 0) should not divide by zero
            SystemTelemetry sameTime = new SystemTelemetry(
                    11L, now, now, "svc-1", Environment.PRODUCTION,
                    50.0, 3_000_000_000L, 0.5, 80.0, 10L, 0L, 80L
            );
            when(stateStore.getSystemTelemetryAtIndex("svc-1:production", 0)).thenReturn(sameTime);
            IncidentResult sameTimeResult = predictor.predict(current);
            assertThat(sameTimeResult.classificationResult()).isNotBlank();
        }
    }

    @Test
    void predictThrowsOnMissingOrEmptyOutputLabelAndOrtException() throws Exception {
        OrtEnvironment env = OrtEnvironment.getEnvironment();
        OrtSession session = mock(OrtSession.class);
        SynchronousTelemetryStateStore stateStore = mock(SynchronousTelemetryStateStore.class);
        OnnxSystemTelemetryToIncidentResultPredictor predictor =
                new OnnxSystemTelemetryToIncidentResultPredictor(env, session, stateStore);

        Instant now = Instant.now();
        SystemTelemetry current = new SystemTelemetry(
                1L, now, now, "svc-1", Environment.DEVELOPMENT,
                10.0, 1000L, 0.1, 20.0, 1L, 0L, 10L
        );

        when(session.getInputNames()).thenReturn(Set.of("float_input"));

        OrtSession.Result emptyResult = mock(OrtSession.Result.class);
        when(emptyResult.get("output_label")).thenReturn(Optional.empty());
        when(session.run(any(Map.class))).thenReturn(emptyResult);

        assertThatThrownBy(() -> predictor.predict(current))
                .isInstanceOf(OrtInvalidResultException.class);

        OnnxValue emptyArrayVal = mock(OnnxValue.class);
        when(emptyArrayVal.getValue()).thenReturn(new String[0]);
        OrtSession.Result zeroLenResult = mock(OrtSession.Result.class);
        when(zeroLenResult.get("output_label")).thenReturn(Optional.of(emptyArrayVal));
        when(session.run(any(Map.class))).thenReturn(zeroLenResult);

        assertThatThrownBy(() -> predictor.predict(current))
                .isInstanceOf(OrtInvalidResultException.class);

        when(session.run(any(Map.class))).thenThrow(new OrtException("ort fail"));
        assertThatThrownBy(() -> predictor.predict(current))
                .isInstanceOf(OrtResultCreationException.class);
    }
}
