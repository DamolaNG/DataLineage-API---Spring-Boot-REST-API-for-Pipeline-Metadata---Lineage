package com.damolang.datalineage.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record ColumnLineageBatchRequest(
        @NotEmpty @Valid List<Mapping> mappings
) {
    public record Mapping(
            @NotNull UUID sourceDatasourceId,
            @NotBlank @Size(max = 255) String sourceColumn,
            @NotNull UUID targetDatasourceId,
            @NotBlank @Size(max = 255) String targetColumn,
            @Size(max = 500) String transformation
    ) {}
}
