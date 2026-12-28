package org.microservicemanagement.treetriage.controller;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.dto.authentication.AuthenticationRequestDTO;
import org.microservicemanagement.treetriage.dto.authentication.AuthenticationResponseDTO;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultPayloadDTO;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultResponseDTO;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultUpdateDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesPayloadDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesResponseDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesUpdateDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.*;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsPayloadDTO;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsResponseDTO;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsUpdateDTO;
import org.microservicemanagement.treetriage.dto.users.UsersPayloadDTO;
import org.microservicemanagement.treetriage.dto.users.UsersResponseDTO;
import org.microservicemanagement.treetriage.dto.users.UsersUpdateDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesPayloadDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesResponseDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesUpdateDTO;
import org.microservicemanagement.treetriage.enums.Environment;
import org.microservicemanagement.treetriage.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ControllersTest {

    @Test
    void authenticationControllerDelegatesToService() {
        PasswordAuthenticationService authService = mock(PasswordAuthenticationService.class);
        AuthenticationController controller = new AuthenticationController(authService);

        AuthenticationRequestDTO req = new AuthenticationRequestDTO("a@b.com", "pw");
        ResponseEntity<AuthenticationResponseDTO> resp = ResponseEntity.ok(new AuthenticationResponseDTO(1L, "a@b.com"));
        when(authService.authenticate(req)).thenReturn(Mono.just(resp));

        assertThat(controller.authenticatePayload(req).block()).isEqualTo(resp);
    }

    @Test
    void incidentResultControllerDelegatesAllEndpoints() {
        IncidentResultService service = mock(IncidentResultService.class);
        IncidentResultController controller = new IncidentResultController(service);

        IncidentResultResponseDTO dto = new IncidentResultResponseDTO(10L, "svc", Environment.PRODUCTION, "healthy");
        when(service.streamIncidents(null)).thenReturn(Flux.just(dto));
        when(service.addIncidentResult(any())).thenReturn(Mono.just(dto));
        when(service.removeIncidentResult(10L)).thenReturn(Mono.empty());
        when(service.findIncidentResult(10L)).thenReturn(Mono.just(dto));
        when(service.findAllIncidentResult()).thenReturn(Flux.just(dto));
        when(service.updateIncidentResult(eq(10L), any())).thenReturn(Mono.just(dto));

        List<ServerSentEvent<IncidentResultResponseDTO>> events = controller.getIncidents(null).collectList().block();
        assertThat(events).hasSize(1);
        assertThat(events.getFirst().id()).isEqualTo("10");
        assertThat(events.getFirst().event()).isEqualTo("incident");
        assertThat(events.getFirst().data()).isEqualTo(dto);

        assertThat(controller.submitIncidentResult(new IncidentResultPayloadDTO(Instant.now(), 1L, 1L, "healthy")).block()).isEqualTo(dto);
        assertThat(controller.readIncidentResult(10L).block()).isEqualTo(dto);
        assertThat(controller.readAllIncidentResult().collectList().block()).containsExactly(dto);
        assertThat(controller.updateIncidentResult(10L, new IncidentResultUpdateDTO(null, null, null, "healthy")).block()).isEqualTo(dto);
        controller.deleteIncidentResult(10L).block();
    }

    @Test
    void rolesControllerDelegatesAllEndpoints() {
        RolesService service = mock(RolesService.class);
        RolesController controller = new RolesController(service);

        RolesResponseDTO dto = new RolesResponseDTO(1L, "SRE");
        when(service.addRoles(any())).thenReturn(Mono.just(dto));
        when(service.removeRoles(1L)).thenReturn(Mono.empty());
        when(service.findRoles(1L)).thenReturn(Mono.just(dto));
        when(service.findAllRoles()).thenReturn(Flux.just(dto));
        when(service.updateRoles(eq(1L), any())).thenReturn(Mono.just(dto));

        assertThat(controller.submitRoles(new RolesPayloadDTO("SRE")).block()).isEqualTo(dto);
        assertThat(controller.readRoles(1L).block()).isEqualTo(dto);
        assertThat(controller.readAllRoles().collectList().block()).containsExactly(dto);
        assertThat(controller.updateRoles(1L, new RolesUpdateDTO("DEV")).block()).isEqualTo(dto);
        controller.deleteRoles(1L).block();
    }

    @Test
    void systemTelemetryControllerDelegatesAllEndpoints() {
        SystemTelemetryService service = mock(SystemTelemetryService.class);
        SystemTelemetryController controller = new SystemTelemetryController(service);

        Instant now = Instant.now();
        TelemetryResponseDTO dto = new TelemetryResponseDTO(
                1L, now, "svc", Environment.DEVELOPMENT,
                new SystemMetricsDTO(10.0, 100L, 0.1, 20.0, 1L, 0L, 5L)
        );
        when(service.addSystemTelemetry(any())).thenReturn(Mono.just(dto));
        when(service.removeSystemTelemetry(1L)).thenReturn(Mono.empty());
        when(service.findSystemTelemetry(1L)).thenReturn(Mono.just(dto));
        when(service.findAllSystemTelemetry()).thenReturn(Flux.just(dto));
        when(service.updateSystemTelemetry(eq(1L), any())).thenReturn(Mono.just(dto));

        assertThat(controller.submitTelemetry(new TelemetryPayloadDTO(now, "svc", Environment.DEVELOPMENT,
                new SystemMetricsPayloadDTO(10.0, 100L, 0.1, 20.0, 1L, 0L, 5L))).block()).isEqualTo(dto);
        assertThat(controller.readTelemetry(1L).block()).isEqualTo(dto);
        assertThat(controller.readAllTelemetry().collectList().block()).containsExactly(dto);
        assertThat(controller.updateTelemetry(1L, new TelemetryUpdateDTO(null, null, null, null)).block()).isEqualTo(dto);
        controller.deleteTelemetry(1L).block();
    }

    @Test
    void treetriageModelsControllerDelegatesAllEndpoints() {
        TreetriageModelsService service = mock(TreetriageModelsService.class);
        TreetriageModelsController controller = new TreetriageModelsController(service);

        TreetriageModelsResponseDTO dto = new TreetriageModelsResponseDTO(1L, "MODEL_1.onnx");
        when(service.addTreetriageModels(any())).thenReturn(Mono.just(dto));
        when(service.removeTreetriageModels(1L)).thenReturn(Mono.empty());
        when(service.findTreetriageModels(1L)).thenReturn(Mono.just(dto));
        when(service.findAllTreetriageModels()).thenReturn(Flux.just(dto));
        when(service.updateTreetriageModels(eq(1L), any())).thenReturn(Mono.just(dto));

        assertThat(controller.submitTreetriageModels(new TreetriageModelsPayloadDTO("MODEL_1.onnx", "s3://b/")).block()).isEqualTo(dto);
        assertThat(controller.readTreetriageModels(1L).block()).isEqualTo(dto);
        assertThat(controller.readAllTreetriageModels().collectList().block()).containsExactly(dto);
        assertThat(controller.updateTreetriageModels(1L, new TreetriageModelsUpdateDTO("M2", "s3://b/")).block()).isEqualTo(dto);
        controller.deleteTreetriageModels(1L).block();
    }

    @Test
    void usersControllerDelegatesAllEndpoints() {
        UsersService service = mock(UsersService.class);
        UsersController controller = new UsersController(service);

        UsersResponseDTO dto = new UsersResponseDTO(1L, "a@b.com", true);
        when(service.addUsers(any())).thenReturn(Mono.just(dto));
        when(service.removeUsers(1L)).thenReturn(Mono.empty());
        when(service.findUsers(1L)).thenReturn(Mono.just(dto));
        when(service.findAllUsers()).thenReturn(Flux.just(dto));
        when(service.updateUsers(eq(1L), any())).thenReturn(Mono.just(dto));

        assertThat(controller.submitUsers(new UsersPayloadDTO("a@b.com", "pw", true)).block()).isEqualTo(dto);
        assertThat(controller.readUsers(1L).block()).isEqualTo(dto);
        assertThat(controller.readAllUsers().collectList().block()).containsExactly(dto);
        assertThat(controller.updateUsers(1L, new UsersUpdateDTO("b@c.com", null, false)).block()).isEqualTo(dto);
        controller.deleteUsers(1L).block();
    }

    @Test
    void usersRolesControllerDelegatesAllEndpoints() {
        UsersRolesService service = mock(UsersRolesService.class);
        UsersRolesController controller = new UsersRolesController(service);

        UsersRolesResponseDTO dto = new UsersRolesResponseDTO(1L, 10L, 2L);
        when(service.addUsersRoles(any())).thenReturn(Mono.just(dto));
        when(service.removeUsersRoles(1L)).thenReturn(Mono.empty());
        when(service.findUsersRoles(1L)).thenReturn(Mono.just(dto));
        when(service.findAllUsersRoles()).thenReturn(Flux.just(dto));
        when(service.updateUsersRoles(eq(1L), any())).thenReturn(Mono.just(dto));

        assertThat(controller.submitUsersRoles(new UsersRolesPayloadDTO(10L, 2L)).block()).isEqualTo(dto);
        assertThat(controller.readUsersRoles(1L).block()).isEqualTo(dto);
        assertThat(controller.readAllUsersRoles().collectList().block()).containsExactly(dto);
        assertThat(controller.updateUsersRoles(1L, new UsersRolesUpdateDTO(11L, 3L)).block()).isEqualTo(dto);
        controller.deleteUsersRoles(1L).block();
    }
}
