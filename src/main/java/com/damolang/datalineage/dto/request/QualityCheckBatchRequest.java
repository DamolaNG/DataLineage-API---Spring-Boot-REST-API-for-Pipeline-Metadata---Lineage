package com.damolang.datalineage.dto.request;

import com.damolang.datalineage.entity.CheckType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record QualityCheckBatchRequest(
        @NotEmpty @Valid List<Check> checks
) {
    public record Check(
            @NotNull UUID datasourceId,
            @NotBlank String checkName,
            @NotNull CheckType checkType,
            @NotNull Boolean passed,
            @PositiveOrZero Long recordsChecked,
            @PositiveOrZero Long recordsFailed,
            LocalDateTime executedAt
    ) {}
}
