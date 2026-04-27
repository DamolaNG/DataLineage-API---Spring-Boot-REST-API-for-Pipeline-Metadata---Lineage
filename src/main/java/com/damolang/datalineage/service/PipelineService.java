package com.damolang.datalineage.service;

import com.damolang.datalineage.dto.request.CreatePipelineRequest;
import com.damolang.datalineage.dto.response.PipelineResponse;
import com.damolang.datalineage.entity.DataSource;
import com.damolang.datalineage.entity.Pipeline;
import com.damolang.datalineage.exception.ResourceNotFoundException;
import com.damolang.datalineage.mapper.PipelineMapper;
import com.damolang.datalineage.repository.PipelineRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class PipelineService {

    private final PipelineRepository repository;
    private final DataSourceService dataSourceService;

    public PipelineService(PipelineRepository repository, DataSourceService dataSourceService) {
        this.repository = repository;
        this.dataSourceService = dataSourceService;
    }

    public PipelineResponse create(CreatePipelineRequest request) {
        DataSource source = dataSourceService.loadActive(request.sourceId());
        DataSource target = dataSourceService.loadActive(request.targetId());

        Pipeline pipeline = new Pipeline();
        pipeline.setName(request.name());
        pipeline.setDescription(request.description());
        pipeline.setSchedule(request.schedule());
        pipeline.setOwner(request.owner());
        pipeline.setSource(source);
        pipeline.setTarget(target);

        return PipelineMapper.toResponse(repository.save(pipeline));
    }

    @Transactional(readOnly = true)
    public Page<PipelineResponse> findAll(String owner, UUID sourceId, UUID targetId, Pageable pageable) {
        return repository.findFiltered(owner, sourceId, targetId, pageable)
                .map(PipelineMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public PipelineResponse findById(UUID id) {
        return PipelineMapper.toResponse(load(id));
    }

    @Transactional(readOnly = true)
    public Pipeline load(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline", id));
    }

    public PipelineResponse update(UUID id, CreatePipelineRequest request) {
        Pipeline pipeline = load(id);
        pipeline.setName(request.name());
        pipeline.setDescription(request.description());
        pipeline.setSchedule(request.schedule());
        pipeline.setOwner(request.owner());

        if (!pipeline.getSource().getId().equals(request.sourceId())) {
            pipeline.setSource(dataSourceService.loadActive(request.sourceId()));
        }
        if (!pipeline.getTarget().getId().equals(request.targetId())) {
            pipeline.setTarget(dataSourceService.loadActive(request.targetId()));
        }

        return PipelineMapper.toResponse(repository.save(pipeline));
    }
}
