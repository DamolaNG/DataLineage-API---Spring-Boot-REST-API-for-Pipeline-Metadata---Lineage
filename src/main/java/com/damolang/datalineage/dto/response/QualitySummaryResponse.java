package com.damolang.datalineage.dto.response;

import java.util.List;
import java.util.UUID;

public record QualitySummaryResponse(
        long totalChecks,
        long totalPassed,
        long totalFailed,
        double passRate,
        List<DatasourceQuality> byDatasource
) {
    public record DatasourceQuality(
            UUID datasourceId,
            String datasourceName,
            long totalChecks,
            long totalPassed,
            double passRate
    ) {}
}
