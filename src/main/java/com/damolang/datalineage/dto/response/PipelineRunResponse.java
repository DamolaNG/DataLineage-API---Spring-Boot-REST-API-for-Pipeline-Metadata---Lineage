package com.damolang.datalineage.dto.response;

import com.damolang.datalineage.entity.RunStatus;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public record PipelineRunResponse(
        UUID id,
        UUID pipelineId,
        String pipelineName,
        RunStatus status,
        LocalDateTime startedAt,
        LocalDateTime finishedAt,
        Long recordsRead,
        Long recordsWritten,
        String errorMessage,
        Map<String, Object> metadata
) {}
