package com.damolang.datalineage.dto.request;

import com.damolang.datalineage.entity.DataClassification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDataSourceRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 100) String schemaName,
        @Size(max = 100) String sourceSystem,
        @Size(max = 100) String owner,
        DataClassification classification,
        String description
) {}
