package com.damolang.datalineage.service;

import com.damolang.datalineage.dto.response.LineageGraphResponse;
import com.damolang.datalineage.entity.DataClassification;
import com.damolang.datalineage.entity.DataSource;
import com.damolang.datalineage.entity.Pipeline;
import com.damolang.datalineage.exception.ResourceNotFoundException;
import com.damolang.datalineage.repository.ColumnLineageRepository;
import com.damolang.datalineage.repository.DataSourceRepository;
import com.damolang.datalineage.repository.PipelineRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LineageServiceTest {

    @Mock
    private DataSourceRepository dataSourceRepository;

    @Mock
    private PipelineRepository pipelineRepository;

    @Mock
    private ColumnLineageRepository columnLineageRepository;

    @InjectMocks
    private LineageService service;

    @Test
    void upstream_returnsBfsTraversal() {
        DataSource bronze = ds("transactions_raw", "bronze");
        DataSource silver = ds("transactions_cleansed", "silver");
        DataSource gold = ds("transaction_daily_agg", "gold");

        Pipeline bronzeToSilver = pipeline("ingest", bronze, silver);
        Pipeline silverToGold = pipeline("aggregate", silver, gold);

        when(dataSourceRepository.findByIdAndDeletedFalse(gold.getId())).thenReturn(Optional.of(gold));
        when(pipelineRepository.findByTargetId(gold.getId())).thenReturn(List.of(silverToGold));
        when(pipelineRepository.findByTargetId(silver.getId())).thenReturn(List.of(bronzeToSilver));
        when(pipelineRepository.findByTargetId(bronze.getId())).thenReturn(List.of());

        LineageGraphResponse response = service.getUpstreamLineage(gold.getId(), 5);

        assertThat(response.direction()).isEqualTo(LineageGraphResponse.Direction.UPSTREAM);
        assertThat(response.root().id()).isEqualTo(gold.getId());
        assertThat(response.nodes()).hasSize(2);
        assertThat(response.nodes()).extracting(LineageGraphResponse.LineageNode::name)
                .containsExactlyInAnyOrder("transactions_cleansed", "transactions_raw");
        assertThat(response.edges()).hasSize(2);
    }

    @Test
    void upstream_whenDatasourceMissing_throws() {
        UUID id = UUID.randomUUID();
        when(dataSourceRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUpstreamLineage(id, 5))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void upstream_respectsMaxDepth() {
        DataSource a = ds("a", "bronze");
        DataSource b = ds("b", "silver");
        DataSource c = ds("c", "gold");

        Pipeline aToB = pipeline("p1", a, b);
        Pipeline bToC = pipeline("p2", b, c);

        when(dataSourceRepository.findByIdAndDeletedFalse(c.getId())).thenReturn(Optional.of(c));
        when(pipelineRepository.findByTargetId(c.getId())).thenReturn(List.of(bToC));

        LineageGraphResponse response = service.getUpstreamLineage(c.getId(), 1);

        assertThat(response.nodes()).hasSize(1);
        assertThat(response.nodes().get(0).name()).isEqualTo("b");
    }

    private DataSource ds(String name, String schema) {
        DataSource d = new DataSource();
        d.setId(UUID.randomUUID());
        d.setName(name);
        d.setSchemaName(schema);
        d.setClassification(DataClassification.INTERNAL);
        return d;
    }

    private Pipeline pipeline(String name, DataSource source, DataSource target) {
        Pipeline p = new Pipeline();
        p.setId(UUID.randomUUID());
        p.setName(name);
        p.setSource(source);
        p.setTarget(target);
        return p;
    }
}
