package com.damolang.datalineage.repository;

import com.damolang.datalineage.entity.Pipeline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PipelineRepository extends JpaRepository<Pipeline, UUID> {

    @Query("""
            SELECT p FROM Pipeline p
            WHERE (:owner IS NULL OR p.owner = :owner)
              AND (:sourceId IS NULL OR p.source.id = :sourceId)
              AND (:targetId IS NULL OR p.target.id = :targetId)
            """)
    Page<Pipeline> findFiltered(
            @Param("owner") String owner,
            @Param("sourceId") UUID sourceId,
            @Param("targetId") UUID targetId,
            Pageable pageable
    );

    List<Pipeline> findBySourceId(UUID sourceId);

    List<Pipeline> findByTargetId(UUID targetId);
}
