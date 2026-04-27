package com.damolang.datalineage.dto.response;

import java.util.List;
import java.util.UUID;

public record ColumnTraceResponse(
        UUID datasourceId,
        String datasourceName,
        String column,
        List<TraceStep> steps
) {
    public record TraceStep(
            int depth,
            UUID pipelineId,
            String pipelineName,
            UUID sourceDatasourceId,
            String sourceDatasourceName,
            String sourceColumn,
            UUID targetDatasourceId,
            String targetDatasourceName,
            String targetColumn,
            String transformation
    ) {}
}
