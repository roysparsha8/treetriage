package org.microservicemanagement.treetriage.component.predictor;

import org.microservicemanagement.treetriage.model.IncidentResult;
import org.microservicemanagement.treetriage.model.SystemTelemetry;

public interface Predictor<I, O> {
    O predict(I systemTelemetry) throws Exception;
}
