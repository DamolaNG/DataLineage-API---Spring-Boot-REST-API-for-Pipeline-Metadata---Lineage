package com.damolang.datalineage.repository;

import com.damolang.datalineage.entity.QualityCheck;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface QualityCheckRepository extends JpaRepository<QualityCheck, UUID> {

    List<QualityCheck> findByPipelineRunId(UUID pipelineRunId);

    Page<QualityCheck> findByDatasourceIdOrderByExecutedAtDesc(UUID datasourceId, Pageable pageable);

    @Query("""
            SELECT qc.datasource.id AS datasourceId,
                   qc.datasource.name AS datasourceName,
                   COUNT(qc) AS total,
                   SUM(CASE WHEN qc.passed = true THEN 1 ELSE 0 END) AS passed
            FROM QualityCheck qc
            GROUP BY qc.datasource.id, qc.datasource.name
            """)
    List<DatasourceQualityRow> aggregateByDatasource();

    interface DatasourceQualityRow {
        UUID getDatasourceId();
        String getDatasourceName();
        Long getTotal();
        Long getPassed();
    }
}
