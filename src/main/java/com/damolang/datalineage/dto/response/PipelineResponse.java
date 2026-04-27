package com.damolang.datalineage.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record PipelineResponse(
        UUID id,
        String name,
        String description,
        String schedule,
        String owner,
        DataSourceSummary source,
        DataSourceSummary target,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record DataSourceSummary(UUID id, String name, String schemaName) {}
}
