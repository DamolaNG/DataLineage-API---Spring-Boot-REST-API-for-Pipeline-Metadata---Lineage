package com.damolang.datalineage.dto.response;

import java.util.UUID;

public record ColumnLineageResponse(
        UUID id,
        UUID pipelineId,
        UUID sourceDatasourceId,
        String sourceDatasourceName,
        String sourceColumn,
        UUID targetDatasourceId,
        String targetDatasourceName,
        String targetColumn,
        String transformation
) {}
