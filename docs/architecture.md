# Architecture

## Layering

```
┌─────────────────────────────────────────────────────────────┐
│ Controller layer (com.damolang.datalineage.controller)      │
│   - Maps HTTP to service calls                              │
│   - jakarta-validation on request bodies                    │
│   - OpenAPI annotations for Swagger UI                      │
│   - Returns DTOs only — never JPA entities                  │
└────────────────────────────┬────────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────────┐
│ Service layer (com.damolang.datalineage.service)            │
│   - @Transactional boundary                                 │
│   - Business rules and validation                           │
│   - Cross-entity coordination (Pipeline → DataSources, etc) │
│   - Maps between DTOs and entities                          │
└────────────────────────────┬────────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────────┐
│ Repository layer (com.damolang.datalineage.repository)      │
│   - Spring Data JPA interfaces                              │
│   - Custom JPQL via @Query for filtering and aggregation    │
└────────────────────────────┬────────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────────┐
│ PostgreSQL 15                                               │
│   - Schema managed by Flyway (V1..V6)                       │
│   - Custom ENUM types: data_classification, run_status,     │
│     check_type                                              │
│   - JSONB metadata column on pipeline_runs                  │
│   - Foreign keys for referential integrity                  │
└─────────────────────────────────────────────────────────────┘
```

## Data model

Five entities, all linked through PostgreSQL foreign keys:

```
                          ┌─────────────┐
                          │ DataSource  │  ← owner, classification, schema
                          └──────┬──────┘
                                 │ source_id, target_id (FK)
                                 ▼
                          ┌─────────────┐
                          │  Pipeline   │  ← name, schedule, owner
                          └──────┬──────┘
                  pipeline_id ───┼───────────────┐
                                 ▼               ▼
                          ┌─────────────┐ ┌──────────────┐
                          │ PipelineRun │ │ColumnLineage │  ← src col → tgt col,
                          └──────┬──────┘ └──────────────┘    transformation
                  run_id ────────│
                                 ▼
                          ┌──────────────┐
                          │ QualityCheck │  ← check_type, passed,
                          └──────────────┘    records_checked/failed
```

## Lineage traversal

`LineageService` exposes BFS over the pipeline graph:

- **Upstream** from a DataSource: walk `pipelineRepository.findByTargetId` —
  every pipeline whose target is the current node yields its source as the
  next node.
- **Downstream**: mirror — `findBySourceId`.
- **Column trace**: walk `columnLineageRepository.findByTargetDatasourceIdAndTargetColumn`
  to climb the chain of (datasource, column) pairs back to origin.

`maxDepth` bounds traversal to keep responses bounded for deep pipelines.

## Why PostgreSQL custom ENUMs

`CREATE TYPE ... AS ENUM` in PostgreSQL gives:
- Type-safe storage at the database level (cannot insert arbitrary strings)
- Smaller storage than VARCHAR
- Cleaner schema diffs

Hibernate 6 handles the round-trip with
`@Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.NAMED_ENUM)` plus
`columnDefinition = "data_classification"` on the `@Column`. Since
`spring.jpa.hibernate.ddl-auto: none`, Flyway is the only writer to the
schema — Hibernate just reads/writes data.

## Soft deletes

`DataSource` has a `deleted` boolean. Repository queries filter
`deleted = false` (`findByIdAndDeletedFalse`, `findFiltered`) so a deleted
data source is invisible to clients but its FK references from existing
pipelines and lineage still resolve.
