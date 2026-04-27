package com.damolang.datalineage.service;

import com.damolang.datalineage.dto.request.CreatePipelineRequest;
import com.damolang.datalineage.entity.DataSource;
import com.damolang.datalineage.entity.Pipeline;
import com.damolang.datalineage.exception.ResourceNotFoundException;
import com.damolang.datalineage.repository.PipelineRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PipelineServiceTest {

    @Mock
    private PipelineRepository repository;

    @Mock
    private DataSourceService dataSourceService;

    @InjectMocks
    private PipelineService service;

    @Test
    void create_resolvesSourceAndTargetAndSaves() {
        UUID sourceId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();

        DataSource source = new DataSource();
        source.setId(sourceId);
        source.setName("transactions_raw");
        source.setSchemaName("bronze");

        DataSource target = new DataSource();
        target.setId(targetId);
        target.setName("transactions_cleansed");
        target.setSchemaName("silver");

        when(dataSourceService.loadActive(sourceId)).thenReturn(source);
        when(dataSourceService.loadActive(targetId)).thenReturn(target);
        when(repository.save(any(Pipeline.class))).thenAnswer(inv -> {
            Pipeline p = inv.getArgument(0);
            p.setId(UUID.randomUUID());
            return p;
        });

        var request = new CreatePipelineRequest(
                "ingest_transactions_daily", "desc", "0 2 * * *",
                "data-platform", sourceId, targetId
        );

        var response = service.create(request);

        assertThat(response.name()).isEqualTo("ingest_transactions_daily");
        assertThat(response.source().id()).isEqualTo(sourceId);
        assertThat(response.target().id()).isEqualTo(targetId);
    }

    @Test
    void load_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.load(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
