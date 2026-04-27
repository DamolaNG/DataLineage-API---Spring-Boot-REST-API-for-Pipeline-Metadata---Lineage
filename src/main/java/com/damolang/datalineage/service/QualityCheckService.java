package com.damolang.datalineage.service;

import com.damolang.datalineage.dto.request.QualityCheckBatchRequest;
import com.damolang.datalineage.dto.response.QualityCheckResponse;
import com.damolang.datalineage.dto.response.QualitySummaryResponse;
import com.damolang.datalineage.entity.PipelineRun;
import com.damolang.datalineage.entity.QualityCheck;
import com.damolang.datalineage.exception.ResourceNotFoundException;
import com.damolang.datalineage.repository.PipelineRunRepository;
import com.damolang.datalineage.repository.QualityCheckRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class QualityCheckService {

    private final QualityCheckRepository repository;
    private final PipelineRunRepository pipelineRunRepository;
    private final DataSourceService dataSourceService;

    public QualityCheckService(QualityCheckRepository repository,
                               PipelineRunRepository pipelineRunRepository,
                               DataSourceService dataSourceService) {
        this.repository = repository;
        this.pipelineRunRepository = pipelineRunRepository;
        this.dataSourceService = dataSourceService;
    }

    public List<QualityCheckResponse> recordBatch(UUID runId, QualityCheckBatchRequest request) {
        PipelineRun run = pipelineRunRepository.findById(runId)
                .orElseThrow(() -> new ResourceNotFoundException("PipelineRun", runId));

        List<QualityCheck> entities = request.checks().stream()
                .map(check -> {
                    QualityCheck qc = new QualityCheck();
                    qc.setPipelineRun(run);
                    qc.setDatasource(dataSourceService.loadActive(check.datasourceId()));
                    qc.setCheckName(check.checkName());
                    qc.setCheckType(check.checkType());
                    qc.setPassed(check.passed());
                    qc.setRecordsChecked(check.recordsChecked() != null ? check.recordsChecked() : 0L);
                    qc.setRecordsFailed(check.recordsFailed() != null ? check.recordsFailed() : 0L);
                    qc.setExecutedAt(check.executedAt() != null ? check.executedAt() : LocalDateTime.now());
                    return qc;
                })
                .toList();

        return repository.saveAll(entities).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<QualityCheckResponse> findHistory(UUID datasourceId, Pageable pageable) {
        dataSourceService.loadActive(datasourceId);
        return repository.findByDatasourceIdOrderByExecutedAtDesc(datasourceId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<QualityCheckResponse> findByRunId(UUID runId) {
        return repository.findByPipelineRunId(runId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public QualitySummaryResponse summary() {
        var rows = repository.aggregateByDatasource();
        long totalChecks = 0;
        long totalPassed = 0;
        var byDs = rows.stream().map(r -> {
            long total = r.getTotal() == null ? 0 : r.getTotal();
            long passed = r.getPassed() == null ? 0 : r.getPassed();
            double rate = total == 0 ? 0.0 : (double) passed / total;
            return new QualitySummaryResponse.DatasourceQuality(
                    r.getDatasourceId(), r.getDatasourceName(), total, passed, round(rate));
        }).toList();
        for (var r : rows) {
            totalChecks += r.getTotal() == null ? 0 : r.getTotal();
            totalPassed += r.getPassed() == null ? 0 : r.getPassed();
        }
        long totalFailed = totalChecks - totalPassed;
        double overallRate = totalChecks == 0 ? 0.0 : (double) totalPassed / totalChecks;
        return new QualitySummaryResponse(totalChecks, totalPassed, totalFailed, round(overallRate), byDs);
    }

    private QualityCheckResponse toResponse(QualityCheck qc) {
        return new QualityCheckResponse(
                qc.getId(),
                qc.getPipelineRun().getId(),
                qc.getDatasource().getId(),
                qc.getCheckName(),
                qc.getCheckType(),
                qc.getPassed(),
                qc.getRecordsChecked(),
                qc.getRecordsFailed(),
                qc.getExecutedAt()
        );
    }

    private static double round(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }
}
