package com.damolang.datalineage.dto.response;

import com.damolang.datalineage.entity.DataClassification;

import java.util.List;
import java.util.UUID;

public record LineageGraphResponse(
        Direction direction,
        int maxDepth,
        LineageNode root,
        List<LineageNode> nodes,
        List<LineageEdge> edges
) {
    public enum Direction { UPSTREAM, DOWNSTREAM }

    public record LineageNode(
            UUID id,
            String name,
            String schemaName,
            String owner,
            DataClassification classification,
            int depth
    ) {}

    public record LineageEdge(
            UUID sourceDatasourceId,
            UUID targetDatasourceId,
            UUID pipelineId,
            String pipelineName
    ) {}
}
