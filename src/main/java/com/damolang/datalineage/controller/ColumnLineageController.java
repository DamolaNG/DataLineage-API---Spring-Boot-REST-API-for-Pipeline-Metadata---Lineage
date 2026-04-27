package com.damolang.datalineage.controller;

import com.damolang.datalineage.dto.request.ColumnLineageBatchRequest;
import com.damolang.datalineage.dto.response.ColumnLineageResponse;
import com.damolang.datalineage.dto.response.ColumnTraceResponse;
import com.damolang.datalineage.service.ColumnLineageService;
import com.damolang.datalineage.service.LineageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Tag(name = "Column Lineage", description = "Register and trace column-level lineage")
public class ColumnLineageController {

    private final ColumnLineageService service;
    private final LineageService lineageService;

    public ColumnLineageController(ColumnLineageService service, LineageService lineageService) {
        this.service = service;
        this.lineageService = lineageService;
    }

    @PostMapping("/api/v1/pipelines/{pipelineId}/lineage")
    @Operation(summary = "Register a batch of column-level mappings for a pipeline")
    public ResponseEntity<List<ColumnLineageResponse>> recordBatch(
            @PathVariable UUID pipelineId,
            @Valid @RequestBody ColumnLineageBatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.recordBatch(pipelineId, request));
    }

    @GetMapping("/api/v1/pipelines/{pipelineId}/lineage")
    @Operation(summary = "Get column lineage mappings for a pipeline")
    public List<ColumnLineageResponse> findByPipeline(@PathVariable UUID pipelineId) {
        return service.findByPipeline(pipelineId);
    }

    @GetMapping("/api/v1/datasources/{id}/columns/{column}/trace")
    @Operation(summary = "Trace a column back to its upstream origins")
    public ColumnTraceResponse traceColumn(
            @PathVariable UUID id,
            @PathVariable String column,
            @RequestParam(defaultValue = "10") int maxDepth) {
        return lineageService.traceColumn(id, column, maxDepth);
    }
}
