package com.damolang.datalineage.mapper;

import com.damolang.datalineage.dto.response.PipelineRunResponse;
import com.damolang.datalineage.entity.PipelineRun;

public final class PipelineRunMapper {

    private PipelineRunMapper() {}

    public static PipelineRunResponse toResponse(PipelineRun run) {
        return new PipelineRunResponse(
                run.getId(),
                run.getPipeline().getId(),
                run.getPipeline().getName(),
                run.getStatus(),
                run.getStartedAt(),
                run.getFinishedAt(),
                run.getRecordsRead(),
                run.getRecordsWritten(),
                run.getErrorMessage(),
                run.getMetadata()
        );
    }
}
