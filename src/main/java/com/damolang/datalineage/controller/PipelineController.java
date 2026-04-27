package com.damolang.datalineage.controller;

import com.damolang.datalineage.dto.request.CreatePipelineRequest;
import com.damolang.datalineage.dto.response.PagedResponse;
import com.damolang.datalineage.dto.response.PipelineResponse;
import com.damolang.datalineage.service.PipelineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pipelines")
@Tag(name = "Pipelines", description = "Manage data pipelines connecting sources to targets")
public class PipelineController {

    private final PipelineService service;

    public PipelineController(PipelineService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Register a new pipeline")
    public ResponseEntity<PipelineResponse> create(@Valid @RequestBody CreatePipelineRequest request) {
        PipelineResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/pipelines/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "List pipelines (paginated, filterable)")
    public PagedResponse<PipelineResponse> findAll(
            @RequestParam(required = false) String owner,
            @RequestParam(required = false) UUID sourceId,
            @RequestParam(required = false) UUID targetId,
            Pageable pageable) {
        return PagedResponse.from(service.findAll(owner, sourceId, targetId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get pipeline by ID with source/target info")
    public PipelineResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update pipeline metadata")
    public PipelineResponse update(@PathVariable UUID id,
                                   @Valid @RequestBody CreatePipelineRequest request) {
        return service.update(id, request);
    }
}
