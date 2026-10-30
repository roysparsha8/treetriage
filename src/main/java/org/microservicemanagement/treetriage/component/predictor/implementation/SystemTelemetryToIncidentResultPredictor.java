package org.microservicemanagement.treetriage.component.predictor.implementation;

import org.microservicemanagement.treetriage.component.predictor.Predictor;
import org.microservicemanagement.treetriage.data.batch.IncidentResult;
import org.microservicemanagement.treetriage.data.batch.SystemTelemetry;

public interface SystemTelemetryToIncidentResultPredictor extends Predictor<SystemTelemetry, IncidentResult> {}
