package com.damolang.datalineage.service;

import com.damolang.datalineage.dto.request.CreatePipelineRunRequest;
import com.damolang.datalineage.dto.request.UpdateRunStatusRequest;
import com.damolang.datalineage.dto.response.PipelineRunResponse;
import com.damolang.datalineage.entity.Pipeline;
import com.damolang.datalineage.entity.PipelineRun;
import com.damolang.datalineage.entity.RunStatus;
import com.damolang.datalineage.exception.ResourceNotFoundException;
import com.damolang.datalineage.mapper.PipelineRunMapper;
import com.damolang.datalineage.repository.PipelineRunRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.UUID;

@Service
@Transactional
public class PipelineRunService {

    private final PipelineRunRepository repository;
    private final PipelineService pipelineService;

    public PipelineRunService(PipelineRunRepository repository, PipelineService pipelineService) {
        this.repository = repository;
        this.pipelineService = pipelineService;
    }

    public PipelineRunResponse start(UUID pipelineId, CreatePipelineRunRequest request) {
        Pipeline pipeline = pipelineService.load(pipelineId);

        PipelineRun run = new PipelineRun();
        run.setPipeline(pipeline);
        run.setStatus(RunStatus.RUNNING);
        run.setStartedAt(request != null && request.startedAt() != null
                ? request.startedAt() : LocalDateTime.now());
        if (request != null && request.metadata() != null) {
            run.setMetadata(new HashMap<>(request.metadata()));
        }
        return PipelineRunMapper.toResponse(repository.save(run));
    }

    public PipelineRunResponse updateStatus(UUID runId, UpdateRunStatusRequest request) {
        PipelineRun run = repository.findById(runId)
                .orElseThrow(() -> new ResourceNotFoundException("PipelineRun", runId));

        run.setStatus(request.status());
        if (request.finishedAt() != null) {
            run.setFinishedAt(request.finishedAt());
        } else if (request.status() != RunStatus.RUNNING && run.getFinishedAt() == null) {
            run.setFinishedAt(LocalDateTime.now());
        }
        if (request.recordsRead() != null) run.setRecordsRead(request.recordsRead());
        if (request.recordsWritten() != null) run.setRecordsWritten(request.recordsWritten());
        if (request.errorMessage() != null) run.setErrorMessage(request.errorMessage());
        if (request.metadata() != null) {
            run.getMetadata().putAll(request.metadata());
        }

        return PipelineRunMapper.toResponse(repository.save(run));
    }

    @Transactional(readOnly = true)
    public PipelineRunResponse findById(UUID id) {
        return repository.findById(id)
                .map(PipelineRunMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("PipelineRun", id));
    }

    @Transactional(readOnly = true)
    public Page<PipelineRunResponse> findByPipelineId(UUID pipelineId, Pageable pageable) {
        pipelineService.load(pipelineId);
        return repository.findByPipelineIdOrderByStartedAtDesc(pipelineId, pageable)
                .map(PipelineRunMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<PipelineRunResponse> findRecent(Pageable pageable) {
        return repository.findAllByOrderByStartedAtDesc(pageable)
                .map(PipelineRunMapper::toResponse);
    }
}
