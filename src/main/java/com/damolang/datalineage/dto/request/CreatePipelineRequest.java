package com.damolang.datalineage.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreatePipelineRequest(
        @NotBlank @Size(max = 255) String name,
        String description,
        @Size(max = 50) String schedule,
        @Size(max = 100) String owner,
        @NotNull UUID sourceId,
        @NotNull UUID targetId
) {}
