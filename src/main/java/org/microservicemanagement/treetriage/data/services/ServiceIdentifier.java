package org.microservicemanagement.treetriage.data.services;

import org.microservicemanagement.treetriage.enums.Environment;

public record ServiceIdentifier(String serviceId, Environment environment) {}
