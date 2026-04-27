package com.damolang.datalineage.mapper;

import com.damolang.datalineage.dto.response.PipelineResponse;
import com.damolang.datalineage.entity.DataSource;
import com.damolang.datalineage.entity.Pipeline;

public final class PipelineMapper {

    private PipelineMapper() {}

    public static PipelineResponse toResponse(Pipeline pipeline) {
        return new PipelineResponse(
                pipeline.getId(),
                pipeline.getName(),
                pipeline.getDescription(),
                pipeline.getSchedule(),
                pipeline.getOwner(),
                summary(pipeline.getSource()),
                summary(pipeline.getTarget()),
                pipeline.getCreatedAt(),
                pipeline.getUpdatedAt()
        );
    }

    private static PipelineResponse.DataSourceSummary summary(DataSource ds) {
        if (ds == null) return null;
        return new PipelineResponse.DataSourceSummary(ds.getId(), ds.getName(), ds.getSchemaName());
    }
}
