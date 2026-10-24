package org.microservicemanagement.treetriage.component.predictor.implementation;

import org.microservicemanagement.treetriage.component.predictor.Predictor;
import org.microservicemanagement.treetriage.model.IncidentResult;
import org.microservicemanagement.treetriage.model.SystemTelemetry;

public interface SystemTelemetryToIncidentResultPredictor extends Predictor<SystemTelemetry, IncidentResult> {}
