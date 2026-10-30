package org.microservicemanagement.treetriage.component.predictor.implementation;

import ai.onnxruntime.*;
import org.microservicemanagement.treetriage.component.SynchronousTelemetryStateStore;
import org.microservicemanagement.treetriage.data.batch.IncidentResult;
import org.microservicemanagement.treetriage.data.batch.SystemTelemetry;
import org.microservicemanagement.treetriage.enums.ClassificationResult;
import org.microservicemanagement.treetriage.exception.runtimeexception.OrtInvalidResultException;
import org.microservicemanagement.treetriage.exception.runtimeexception.OrtResultCreationException;
import org.microservicemanagement.treetriage.exception.runtimeexception.OrtTensorCreationException;
import org.microservicemanagement.treetriage.utils.RedisKeyCreator;
import org.springframework.stereotype.Component;
import reactor.util.function.Tuple3;
import reactor.util.function.Tuples;

import java.util.Map;
import java.util.Optional;


@Component(value = "onnxPredictor")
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
        Long currentMemoryUsage = systemTelemetry.memoryUsageBytes();
        Long currentTimestampInMs = systemTelemetry.timestamp().toEpochMilli();
        Long lastMemoryUsage = 0L;
        Long thirdLastMemoryUsage = 0L;
        Long lastTimestampInMs = 0L;
        SystemTelemetry lastSystemTelemetry = stateStore.getSystemTelemetryAtIndex(key, 0);
        if(lastSystemTelemetry != null) {
            lastMemoryUsage = lastSystemTelemetry.memoryUsageBytes();
            lastTimestampInMs = lastSystemTelemetry.timestamp().toEpochMilli();
        }
        SystemTelemetry thirdLastSystemTelemetry = stateStore.getSystemTelemetryAtIndex(key, 2);
        if(thirdLastSystemTelemetry != null) {
            thirdLastMemoryUsage = thirdLastSystemTelemetry.memoryUsageBytes();
        }
        Float memoryUsageChange = currentMemoryUsage.floatValue() - lastMemoryUsage.floatValue();
        Float memoryUsageChange3 = currentMemoryUsage.floatValue() - thirdLastMemoryUsage.floatValue();
        Float memoryUsageGrowthRate = memoryUsageChange / (currentTimestampInMs.floatValue() - lastTimestampInMs.floatValue());
        return Tuples.of(memoryUsageChange, memoryUsageChange3, memoryUsageGrowthRate);
    }

    private String runModel(float[][] features, Long systemTelemetryId) throws OrtTensorCreationException, OrtResultCreationException {
        try(OnnxTensor onnxTensor = OnnxTensor.createTensor(ortEnvironment, features)) {
            String inputName = ortSession.getInputNames().iterator().next();
            Map<String, OnnxTensor> inputs = Map.ofEntries(Map.entry(inputName, onnxTensor));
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

    @Override
    public IncidentResult predict(SystemTelemetry systemTelemetry) throws OrtTensorCreationException, OrtResultCreationException, OrtInvalidResultException {
        Tuple3<Float, Float, Float> temporalFeatures = getTemporalFeatures(systemTelemetry);
        float cpuUtilization = systemTelemetry.cpuUtilization().floatValue();
        float memoryUsageBytes = systemTelemetry.memoryUsageBytes().floatValue();
        float httpServerErrorRate = systemTelemetry.httpServerErrorRate().floatValue();
        float averageResponseTimeMs = systemTelemetry.averageResponseTimeMs().floatValue();
        float dbActiveConnections = systemTelemetry.dbActiveConnections().floatValue();
        float dbConnectionTimeouts = systemTelemetry.dbConnectionTimeouts().floatValue();
        float threadCount = systemTelemetry.threadCount().floatValue();
        float memoryUsageChange = temporalFeatures.getT1();
        float memoryUsageChange3 = temporalFeatures.getT2();
        float memoryUsageGrowthRate = temporalFeatures.getT3();
        float[][] features = {
                {cpuUtilization, memoryUsageBytes, httpServerErrorRate, averageResponseTimeMs, dbActiveConnections, dbConnectionTimeouts, threadCount, memoryUsageChange, memoryUsageChange3, memoryUsageGrowthRate}
        };
        String label = runModel(features, systemTelemetry.id());
        if(label.equals("NLF")) {
            throw new OrtInvalidResultException("Error as no valid label found for system telemetry with id " + systemTelemetry.id());
        }
        try {
            return new IncidentResult(null, null, systemTelemetry.timestamp(), systemTelemetry.id(), 1L, ClassificationResult.fromValue(label));
        } catch(IllegalArgumentException e) {
            throw new OrtInvalidResultException(e.getMessage());
        }
    }
}
