package org.microservicemanagement.treetriage.service;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsPayloadDTO;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsResponseDTO;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.TreetriageModelsNotFoundException;
import org.microservicemanagement.treetriage.model.TreetriageModels;
import org.microservicemanagement.treetriage.repository.TreetriageModelsRepository;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TreetriageModelsServiceTest {

    @Test
    void crudAndNotFoundWork() {
        TreetriageModelsRepository repo = mock(TreetriageModelsRepository.class);
        TreetriageModelsService service = new TreetriageModelsService(repo);

        TreetriageModels model = new TreetriageModels("MODEL_1.onnx", "s3://bucket/");
        ReflectionTestUtils.setField(model, "id", 1L);

        when(repo.save(any(TreetriageModels.class))).thenAnswer(inv -> {
            TreetriageModels m = inv.getArgument(0);
            if (m.getId() == null) ReflectionTestUtils.setField(m, "id", 1L);
            return Mono.just(m);
        });

        TreetriageModelsResponseDTO created = service.addTreetriageModels(
                new TreetriageModelsPayloadDTO("MODEL_1.onnx", "s3://bucket/")
        ).block();
        assertThat(created).isEqualTo(new TreetriageModelsResponseDTO(1L, "MODEL_1.onnx"));

        when(repo.findById(1L)).thenReturn(Mono.just(model));
        assertThat(service.findTreetriageModels(1L).block()).isEqualTo(created);

        when(repo.findAll()).thenReturn(Flux.just(model));
        assertThat(service.findAllTreetriageModels().collectList().block()).containsExactly(created);

        assertThat(service.updateTreetriageModels(1L, new TreetriageModelsUpdateDTO("MODEL_2.onnx", "s3://b2/")).block())
                .isEqualTo(new TreetriageModelsResponseDTO(1L, "MODEL_2.onnx"));
        assertThat(service.updateTreetriageModels(1L, new TreetriageModelsUpdateDTO(null, null)).block())
                .isEqualTo(new TreetriageModelsResponseDTO(1L, "MODEL_2.onnx"));

        when(repo.delete(model)).thenReturn(Mono.empty());
        service.removeTreetriageModels(1L).block();
        verify(repo).delete(model);

        when(repo.findById(99L)).thenReturn(Mono.empty());
        assertThatThrownBy(() -> service.findTreetriageModels(99L).block()).isInstanceOf(TreetriageModelsNotFoundException.class);
        assertThatThrownBy(() -> service.removeTreetriageModels(99L).block()).isInstanceOf(TreetriageModelsNotFoundException.class);
        assertThatThrownBy(() -> service.updateTreetriageModels(99L, new TreetriageModelsUpdateDTO("a", "b")).block())
                .isInstanceOf(TreetriageModelsNotFoundException.class);

        when(repo.findAll()).thenReturn(Flux.empty());
        assertThatThrownBy(() -> service.findAllTreetriageModels().collectList().block())
                .isInstanceOf(TreetriageModelsNotFoundException.class);
    }
}
