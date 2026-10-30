package org.microservicemanagement.treetriage.utils;


import org.microservicemanagement.treetriage.data.batch.SystemTelemetry;

public class RedisKeyCreator {
    private RedisKeyCreator() {}

    public static String getRedisKey(SystemTelemetry systemTelemetry) {
        String serviceId = systemTelemetry.serviceId();
        String environmentValue = systemTelemetry.environment().getValue();
        return serviceId + ":" + environmentValue;
    }
}
