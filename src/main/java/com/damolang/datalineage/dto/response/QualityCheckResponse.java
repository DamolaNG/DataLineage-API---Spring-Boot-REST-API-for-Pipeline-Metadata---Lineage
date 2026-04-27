package com.damolang.datalineage.dto.response;

import com.damolang.datalineage.entity.CheckType;

import java.time.LocalDateTime;
import java.util.UUID;

public record QualityCheckResponse(
        UUID id,
        UUID pipelineRunId,
        UUID datasourceId,
        String checkName,
        CheckType checkType,
        Boolean passed,
        Long recordsChecked,
        Long recordsFailed,
        LocalDateTime executedAt
) {}
