package org.microservicemanagement.treetriage.exception;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.exception.runtimeexception.*;
import org.microservicemanagement.treetriage.exception.serviceexception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionsTest {

    @Test
    void globalExceptionHandlerReturnsProblemDetailForDataNotFound() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        IncidentResultNotFoundException ex = new IncidentResultNotFoundException("Incident Result not found");

        ProblemDetail detail = handler.handleDataNotFoundException(ex);
        assertThat(detail.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(detail.getTitle()).isEqualTo("Data not found");
        assertThat(detail.getDetail()).isEqualTo("Incident Result not found");
    }

    @Test
    void allRuntimeAndServiceExceptionsConstructProperly() {
        Exception cause = new RuntimeException("root");

        assertThat(new BatchJobStartException("m")).hasMessage("m");
        assertThat(new BatchJobStartException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new BatchJobStopException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new BatchJobStopException("m")).hasMessage("m");
        assertThat(new InvalidS3UrlException("m")).hasMessage("m");
        assertThat(new OnnxRuntimeConfigurationException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new OrtInvalidResultException("m")).hasMessage("m");
        assertThat(new OrtResultCreationException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new OrtTensorCreationException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new ResourceReadException("m", cause)).hasMessage("m").hasCause(cause);

        assertThat(new DataNotFoundException("m")).hasMessage("m");
        assertThat(new DataNotFoundException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new IncidentResultNotFoundException("m")).hasMessage("m");
        assertThat(new IncidentResultNotFoundException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new InvalidIdException("m")).hasMessage("m");
        assertThat(new InvalidIdException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new InvalidIdHashException("m")).hasMessage("m");
        assertThat(new InvalidIdHashException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new InvalidJwtTokenException("m")).hasMessage("m");
        assertThat(new InvalidJwtTokenException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new InvalidOAuthEmailException("m")).hasMessage("m");
        assertThat(new InvalidOAuthEmailException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new InvalidOwnUsageException("m")).hasMessage("m");
        assertThat(new InvalidOwnUsageException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new JwtSignException("m")).hasMessage("m");
        assertThat(new JwtSignException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new OAuthLoginSuccessHandlerException("m")).hasMessage("m");
        assertThat(new OAuthLoginSuccessHandlerException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new ObjectMapperException("m")).hasMessage("m");
        assertThat(new ObjectMapperException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new PublicKeyRetrievalException("m")).hasMessage("m");
        assertThat(new PublicKeyRetrievalException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new RolesNotFoundException("m")).hasMessage("m");
        assertThat(new RolesNotFoundException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new SystemTelemetryNotFoundException("m")).hasMessage("m");
        assertThat(new SystemTelemetryNotFoundException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new TreetriageModelsNotFoundException("m")).hasMessage("m");
        assertThat(new TreetriageModelsNotFoundException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new UserNotAuthenticatedException("m")).hasMessage("m");
        assertThat(new UserNotAuthenticatedException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new UsersNotFoundException("m")).hasMessage("m");
        assertThat(new UsersNotFoundException("m", cause)).hasMessage("m").hasCause(cause);
        assertThat(new UsersRolesNotFoundException("m")).hasMessage("m");
        assertThat(new UsersRolesNotFoundException("m", cause)).hasMessage("m").hasCause(cause);
    }
}
