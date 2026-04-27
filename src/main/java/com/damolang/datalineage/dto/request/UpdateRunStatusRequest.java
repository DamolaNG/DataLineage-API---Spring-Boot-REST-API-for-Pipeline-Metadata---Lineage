package com.damolang.datalineage.dto.request;

import com.damolang.datalineage.entity.RunStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;
import java.util.Map;

public record UpdateRunStatusRequest(
        @NotNull RunStatus status,
        LocalDateTime finishedAt,
        @PositiveOrZero Long recordsRead,
        @PositiveOrZero Long recordsWritten,
        String errorMessage,
        Map<String, Object> metadata
) {}
