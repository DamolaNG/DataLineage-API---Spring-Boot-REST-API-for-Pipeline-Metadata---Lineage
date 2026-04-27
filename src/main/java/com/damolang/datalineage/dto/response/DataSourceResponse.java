package com.damolang.datalineage.dto.response;

import com.damolang.datalineage.entity.DataClassification;

import java.time.LocalDateTime;
import java.util.UUID;

public record DataSourceResponse(
        UUID id,
        String name,
        String schemaName,
        String sourceSystem,
        String owner,
        DataClassification classification,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
