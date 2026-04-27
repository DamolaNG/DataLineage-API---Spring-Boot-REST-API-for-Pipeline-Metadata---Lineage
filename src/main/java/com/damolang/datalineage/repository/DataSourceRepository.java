package com.damolang.datalineage.repository;

import com.damolang.datalineage.entity.DataClassification;
import com.damolang.datalineage.entity.DataSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface DataSourceRepository extends JpaRepository<DataSource, UUID> {

    Optional<DataSource> findByIdAndDeletedFalse(UUID id);

    Optional<DataSource> findByNameAndSchemaNameAndDeletedFalse(String name, String schemaName);

    @Query("""
            SELECT d FROM DataSource d
            WHERE d.deleted = false
              AND (:schema IS NULL OR d.schemaName = :schema)
              AND (:owner IS NULL OR d.owner = :owner)
              AND (:classification IS NULL OR d.classification = :classification)
            """)
    Page<DataSource> findFiltered(
            @Param("schema") String schema,
            @Param("owner") String owner,
            @Param("classification") DataClassification classification,
            Pageable pageable
    );
}
