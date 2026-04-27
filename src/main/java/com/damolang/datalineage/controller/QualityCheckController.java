package com.damolang.datalineage.controller;

import com.damolang.datalineage.dto.request.QualityCheckBatchRequest;
import com.damolang.datalineage.dto.response.PagedResponse;
import com.damolang.datalineage.dto.response.QualityCheckResponse;
import com.damolang.datalineage.dto.response.QualitySummaryResponse;
import com.damolang.datalineage.service.QualityCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Tag(name = "Quality Checks", description = "Submit and inspect data quality results")
public class QualityCheckController {

    private final QualityCheckService service;

    public QualityCheckController(QualityCheckService service) {
        this.service = service;
    }

    @PostMapping("/api/v1/runs/{runId}/quality-checks")
    @Operation(summary = "Submit a batch of quality check results for a pipeline run")
    public ResponseEntity<List<QualityCheckResponse>> recordBatch(
            @PathVariable UUID runId,
            @Valid @RequestBody QualityCheckBatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.recordBatch(runId, request));
    }

    @GetMapping("/api/v1/runs/{runId}/quality-checks")
    @Operation(summary = "List quality checks for a run")
    public List<QualityCheckResponse> findByRun(@PathVariable UUID runId) {
        return service.findByRunId(runId);
    }

    @GetMapping("/api/v1/datasources/{id}/quality/history")
    @Operation(summary = "Quality check history for a data source (most recent first)")
    public PagedResponse<QualityCheckResponse> findHistory(
            @PathVariable UUID id, Pageable pageable) {
        return PagedResponse.from(service.findHistory(id, pageable));
    }

    @GetMapping("/api/v1/quality/summary")
    @Operation(summary = "Aggregate quality dashboard data across all data sources")
    public QualitySummaryResponse summary() {
        return service.summary();
    }
}
