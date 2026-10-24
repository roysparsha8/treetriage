package org.microservicemanagement.treetriage.component.predictor.implementation;

import ai.onnxruntime.*;
import org.microservicemanagement.treetriage.component.SynchronousTelemetryStateStore;
import org.microservicemanagement.treetriage.enums.ClassificationResult;
import org.microservicemanagement.treetriage.exception.runtimeexception.OrtInvalidResultException;
import org.microservicemanagement.treetriage.exception.runtimeexception.OrtResultCreationException;
import org.microservicemanagement.treetriage.exception.runtimeexception.OrtTensorCreationException;
import org.microservicemanagement.treetriage.model.IncidentResult;
import org.microservicemanagement.treetriage.model.SystemTelemetry;
import org.microservicemanagement.treetriage.utils.RedisKeyCreator;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import reactor.util.function.Tuple3;
import reactor.util.function.Tuples;
import tools.jackson.databind.node.JsonNodeFactory;

import java.util.Map;
import java.util.Optional;

@Primary
@Component
public class OnnxSystemTelemetryToIncidentResultPredictor implements SystemTelemetryToIncidentResultPredictor {
    private final OrtEnvironment ortEnvironment;
    private final OrtSession ortSession;
    private final SynchronousTelemetryStateStore stateStore;

    public OnnxSystemTelemetryToIncidentResultPredictor(OrtEnvironment ortEnvironment, OrtSession ortSession, SynchronousTelemetryStateStore stateStore) {
        this.ortEnvironment = ortEnvironment;
        this.ortSession = ortSession;
        this.stateStore = stateStore;
    }

    private Tuple3<Float, Float, Float> getTemporalFeatures(SystemTelemetry systemTelemetry) {
        String key = RedisKeyCreator.getRedisKey(systemTelemetry);
        Long currentMemoryUsage = systemTelemetry.getMemoryUsageBytes();
        Long currentTimestampInMs = systemTelemetry.getTimestamp().toEpochMilli();
        Long lastMemoryUsage = 0L;
        Long thirdLastMemoryUsage = 0L;
        Long lastTimestampInMs = 0L;
        SystemTelemetry lastSystemTelemetry = stateStore.getSystemTelemetryAtIndex(key, 0);
        if(lastSystemTelemetry != null) {
            lastMemoryUsage = lastSystemTelemetry.getMemoryUsageBytes();
            lastTimestampInMs = lastSystemTelemetry.getTimestamp().toEpochMilli();
        }
        SystemTelemetry thirdLastSystemTelemetry = stateStore.getSystemTelemetryAtIndex(key, 2);
        if(thirdLastSystemTelemetry != null) {
            thirdLastMemoryUsage = thirdLastSystemTelemetry.getMemoryUsageBytes();
        }
        Float memoryUsageChange = currentMemoryUsage.floatValue() - lastMemoryUsage.floatValue();
        Float memoryUsageChange3 = currentMemoryUsage.floatValue() - thirdLastMemoryUsage.floatValue();
        Float memoryUsageGrowthRate = memoryUsageChange / (currentTimestampInMs.floatValue() - lastTimestampInMs.floatValue());
        return Tuples.of(memoryUsageChange, memoryUsageChange3, memoryUsageGrowthRate);
    }

    private String runModel(float[][] features, Long systemTelemetryId) throws OrtTensorCreationException, OrtResultCreationException {
        try(OnnxTensor onnxTensor = OnnxTensor.createTensor(ortEnvironment, features)) {
            Map<String, OnnxTensor> inputs = Map.ofEntries(Map.entry("input", onnxTensor));
            try(OrtSession.Result results = ortSession.run(inputs)) {
                Optional<OnnxValue> optionalLabels = results.get("output_label");
                if(optionalLabels.isEmpty()) {
                    return "NLF";
                } else {
                    OnnxValue labels = optionalLabels.get();
                    String[] stringLabels = (String[])labels.getValue();
                    if(stringLabels.length == 0) {
                        return "NLF";
                    } else {
                        return stringLabels[0];
                    }
                }
            } catch(OrtException e) {
                throw new OrtResultCreationException("Error in creating OrtSession.Result for system telemetry with id " + systemTelemetryId, e);
            }
        } catch(OrtException e) {
            throw new OrtTensorCreationException("Error in creating OnnxTensor for system telemetry with id " + systemTelemetryId, e);
        }
    }

    public IncidentResult predict(SystemTelemetry systemTelemetry) throws OrtTensorCreationException, OrtResultCreationException, OrtInvalidResultException {
        Tuple3<Float, Float, Float> temporalFeatures = getTemporalFeatures(systemTelemetry);
        String key = RedisKeyCreator.getRedisKey(systemTelemetry);
        stateStore.addQueue(key, systemTelemetry);
        stateStore.maintainQueueSize(key, 3L);
        float cpuUtilization = systemTelemetry.getCpuUtilization().floatValue();
        float memoryUsageBytes = systemTelemetry.getMemoryUsageBytes().floatValue();
        float httpServerErrorRate = systemTelemetry.getHttpServerErrorRate().floatValue();
        float averageResponseTimeMs = systemTelemetry.getAverageResponseTimeMs().floatValue();
        float dbActiveConnections = systemTelemetry.getDbActiveConnections().floatValue();
        float dbConnectionTimeouts = systemTelemetry.getDbConnectionTimeouts().floatValue();
        float threadCount = systemTelemetry.getThreadCount().floatValue();
        float memoryUsageChange = temporalFeatures.getT1();
        float memoryUsageChange3 = temporalFeatures.getT2();
        float memoryUsageGrowthRate = temporalFeatures.getT3();
        float[][] features = {
                {cpuUtilization, memoryUsageBytes, httpServerErrorRate, averageResponseTimeMs, dbActiveConnections, dbConnectionTimeouts, threadCount, memoryUsageChange, memoryUsageChange3, memoryUsageGrowthRate}
        };
        String label = runModel(features, systemTelemetry.getId());
        if(label.equals("NLF")) {
            throw new OrtInvalidResultException("Error as no valid label found for system telemetry with id " + systemTelemetry.getId());
        }
        try {
            return new IncidentResult(systemTelemetry.getTimestamp(), systemTelemetry.getId(), 1L, ClassificationResult.fromValue(label), JsonNodeFactory.instance.objectNode());
        } catch(IllegalArgumentException e) {
            throw new OrtInvalidResultException(e.getMessage());
        }
    }
}
