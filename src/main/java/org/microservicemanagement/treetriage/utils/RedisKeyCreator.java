package org.microservicemanagement.treetriage.utils;

import org.microservicemanagement.treetriage.model.SystemTelemetry;

public class RedisKeyCreator {
    private RedisKeyCreator() {}

    public static String getRedisKey(SystemTelemetry systemTelemetry) {
        String serviceId = systemTelemetry.getServiceId();
        String environmentValue = systemTelemetry.getEnvironment().getValue();
        return serviceId + ":" + environmentValue;
    }
}
