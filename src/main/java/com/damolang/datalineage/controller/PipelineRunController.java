package com.damolang.datalineage.controller;

import com.damolang.datalineage.dto.request.CreatePipelineRunRequest;
import com.damolang.datalineage.dto.request.UpdateRunStatusRequest;
import com.damolang.datalineage.dto.response.PagedResponse;
import com.damolang.datalineage.dto.response.PipelineRunResponse;
import com.damolang.datalineage.service.PipelineRunService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@Tag(name = "Pipeline Runs", description = "Record and monitor pipeline executions")
public class PipelineRunController {

    private final PipelineRunService service;

    public PipelineRunController(PipelineRunService service) {
        this.service = service;
    }

    @PostMapping("/api/v1/pipelines/{pipelineId}/runs")
    @Operation(summary = "Record a new pipeline run")
    public ResponseEntity<PipelineRunResponse> start(
            @PathVariable UUID pipelineId,
            @RequestBody(required = false) CreatePipelineRunRequest request) {
        PipelineRunResponse created = service.start(pipelineId, request);
        return ResponseEntity.created(URI.create("/api/v1/runs/" + created.id())).body(created);
    }

    @GetMapping("/api/v1/pipelines/{pipelineId}/runs")
    @Operation(summary = "List runs for a pipeline (most recent first)")
    public PagedResponse<PipelineRunResponse> findByPipelineId(
            @PathVariable UUID pipelineId, Pageable pageable) {
        return PagedResponse.from(service.findByPipelineId(pipelineId, pageable));
    }

    @PatchMapping("/api/v1/runs/{id}")
    @Operation(summary = "Update run status (and final metrics)")
    public PipelineRunResponse updateStatus(@PathVariable UUID id,
                                            @Valid @RequestBody UpdateRunStatusRequest request) {
        return service.updateStatus(id, request);
    }

    @GetMapping("/api/v1/runs/{id}")
    @Operation(summary = "Get run details")
    public PipelineRunResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @GetMapping("/api/v1/runs/recent")
    @Operation(summary = "Recent runs across all pipelines")
    public PagedResponse<PipelineRunResponse> findRecent(Pageable pageable) {
        return PagedResponse.from(service.findRecent(pageable));
    }
}
