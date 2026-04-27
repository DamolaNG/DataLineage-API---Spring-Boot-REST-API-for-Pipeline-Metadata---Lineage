package com.damolang.datalineage.service;

import com.damolang.datalineage.dto.request.ColumnLineageBatchRequest;
import com.damolang.datalineage.dto.response.ColumnLineageResponse;
import com.damolang.datalineage.entity.ColumnLineage;
import com.damolang.datalineage.entity.Pipeline;
import com.damolang.datalineage.repository.ColumnLineageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ColumnLineageService {

    private final ColumnLineageRepository repository;
    private final PipelineService pipelineService;
    private final DataSourceService dataSourceService;

    public ColumnLineageService(ColumnLineageRepository repository,
                                PipelineService pipelineService,
                                DataSourceService dataSourceService) {
        this.repository = repository;
        this.pipelineService = pipelineService;
        this.dataSourceService = dataSourceService;
    }

    public List<ColumnLineageResponse> recordBatch(UUID pipelineId, ColumnLineageBatchRequest request) {
        Pipeline pipeline = pipelineService.load(pipelineId);

        List<ColumnLineage> entities = request.mappings().stream().map(m -> {
            ColumnLineage cl = new ColumnLineage();
            cl.setPipeline(pipeline);
            cl.setSourceDatasource(dataSourceService.loadActive(m.sourceDatasourceId()));
            cl.setSourceColumn(m.sourceColumn());
            cl.setTargetDatasource(dataSourceService.loadActive(m.targetDatasourceId()));
            cl.setTargetColumn(m.targetColumn());
            cl.setTransformation(m.transformation() != null ? m.transformation() : "direct");
            return cl;
        }).toList();

        return repository.saveAll(entities).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ColumnLineageResponse> findByPipeline(UUID pipelineId) {
        pipelineService.load(pipelineId);
        return repository.findByPipelineId(pipelineId).stream().map(this::toResponse).toList();
    }

    ColumnLineageResponse toResponse(ColumnLineage cl) {
        return new ColumnLineageResponse(
                cl.getId(),
                cl.getPipeline().getId(),
                cl.getSourceDatasource().getId(),
                cl.getSourceDatasource().getName(),
                cl.getSourceColumn(),
                cl.getTargetDatasource().getId(),
                cl.getTargetDatasource().getName(),
                cl.getTargetColumn(),
                cl.getTransformation()
        );
    }
}
