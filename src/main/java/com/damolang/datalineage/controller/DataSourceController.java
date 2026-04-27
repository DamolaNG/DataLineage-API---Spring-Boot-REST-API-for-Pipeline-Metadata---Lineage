package com.damolang.datalineage.controller;

import com.damolang.datalineage.dto.request.CreateDataSourceRequest;
import com.damolang.datalineage.dto.response.DataSourceResponse;
import com.damolang.datalineage.dto.response.LineageGraphResponse;
import com.damolang.datalineage.dto.response.PagedResponse;
import com.damolang.datalineage.entity.DataClassification;
import com.damolang.datalineage.service.DataSourceService;
import com.damolang.datalineage.service.LineageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/datasources")
@Tag(name = "DataSources", description = "Register and manage dataset metadata")
public class DataSourceController {

    private final DataSourceService service;
    private final LineageService lineageService;

    public DataSourceController(DataSourceService service, LineageService lineageService) {
        this.service = service;
        this.lineageService = lineageService;
    }

    @PostMapping
    @Operation(summary = "Register a new data source")
    public ResponseEntity<DataSourceResponse> create(@Valid @RequestBody CreateDataSourceRequest request) {
        DataSourceResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/datasources/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "List data sources (paginated, filterable)")
    public PagedResponse<DataSourceResponse> findAll(
            @RequestParam(required = false) String schema,
            @RequestParam(required = false) String owner,
            @RequestParam(required = false) DataClassification classification,
            Pageable pageable) {
        return PagedResponse.from(service.findAll(schema, owner, classification, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get data source by ID")
    public DataSourceResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update data source metadata")
    public DataSourceResponse update(@PathVariable UUID id,
                                     @Valid @RequestBody CreateDataSourceRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a data source")
    public void delete(@PathVariable UUID id) {
        service.softDelete(id);
    }

    @GetMapping("/{id}/lineage/upstream")
    @Operation(summary = "What feeds into this data source")
    public LineageGraphResponse upstream(@PathVariable UUID id,
                                         @RequestParam(defaultValue = "10") int maxDepth) {
        return lineageService.getUpstreamLineage(id, maxDepth);
    }

    @GetMapping("/{id}/lineage/downstream")
    @Operation(summary = "What this data source feeds into")
    public LineageGraphResponse downstream(@PathVariable UUID id,
                                           @RequestParam(defaultValue = "10") int maxDepth) {
        return lineageService.getDownstreamLineage(id, maxDepth);
    }
}
