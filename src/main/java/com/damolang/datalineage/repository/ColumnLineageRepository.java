package com.damolang.datalineage.repository;

import com.damolang.datalineage.entity.ColumnLineage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ColumnLineageRepository extends JpaRepository<ColumnLineage, UUID> {

    List<ColumnLineage> findByPipelineId(UUID pipelineId);

    List<ColumnLineage> findBySourceDatasourceIdAndSourceColumn(UUID datasourceId, String column);

    List<ColumnLineage> findByTargetDatasourceIdAndTargetColumn(UUID datasourceId, String column);
}
