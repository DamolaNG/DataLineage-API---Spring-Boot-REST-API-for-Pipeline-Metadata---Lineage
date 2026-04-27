package com.damolang.datalineage.dto.request;

import java.time.LocalDateTime;
import java.util.Map;

public record CreatePipelineRunRequest(
        LocalDateTime startedAt,
        Map<String, Object> metadata
) {}
