# DataLineage API

A RESTful metadata and lineage service for data platforms, built with Java
Spring Boot. Tracks pipeline executions, dataset registrations, column-level
lineage, and data quality metrics across an organisation's data platform.

Think of it as a lightweight, self-hosted version of what OpenLineage, DataHub,
or Marquez do — scoped to a portfolio-demonstrable size.

## What this demonstrates

- Java 17 + Spring Boot 3.2 REST API design
- Layered architecture (Controller → Service → Repository) with DTOs decoupled
  from JPA entities
- PostgreSQL with Flyway migrations (no auto-DDL — Hibernate `ddl-auto: none`)
- PostgreSQL custom `ENUM` types and `JSONB` columns mapped via Hibernate 6
  (`@JdbcTypeCode(SqlTypes.NAMED_ENUM)` / `SqlTypes.JSON`)
- Pagination, filtering, and proper HTTP semantics (201 / 204 / 404 / 409 / 400)
- RFC 7807 `ProblemDetail` error responses via `@RestControllerAdvice`
- Column-level lineage traversal — upstream/downstream BFS graph and column
  trace
- Data quality tracking per pipeline run with aggregate dashboard endpoint
- Full testing pyramid (JUnit 5 + Mockito + MockMvc + Testcontainers)
- Docker + Docker Compose for one-command startup
- SpringDoc OpenAPI with interactive Swagger UI
- GitHub Actions CI

## Quick start

```bash
docker compose -f docker/docker-compose.yml up --build
```

Then open:

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs
- Health: http://localhost:8080/actuator/health

The API ships with banking-realistic seed data (medallion bronze/silver/gold
datasets, AML watchlist screening, FX rate ingestion) so the endpoints have
meaningful content from first startup.

## Endpoints

### DataSources

| Method | Path                                          |
|--------|-----------------------------------------------|
| POST   | /api/v1/datasources                           |
| GET    | /api/v1/datasources                           |
| GET    | /api/v1/datasources/{id}                      |
| PUT    | /api/v1/datasources/{id}                      |
| DELETE | /api/v1/datasources/{id}                      |
| GET    | /api/v1/datasources/{id}/lineage/upstream     |
| GET    | /api/v1/datasources/{id}/lineage/downstream   |
| GET    | /api/v1/datasources/{id}/columns/{col}/trace  |
| GET    | /api/v1/datasources/{id}/quality/history      |

### Pipelines

| Method | Path                                          |
|--------|-----------------------------------------------|
| POST   | /api/v1/pipelines                             |
| GET    | /api/v1/pipelines                             |
| GET    | /api/v1/pipelines/{id}                        |
| PUT    | /api/v1/pipelines/{id}                        |
| GET    | /api/v1/pipelines/{id}/runs                   |
| POST   | /api/v1/pipelines/{id}/runs                   |
| POST   | /api/v1/pipelines/{id}/lineage                |
| GET    | /api/v1/pipelines/{id}/lineage                |

### Pipeline runs and quality

| Method | Path                                          |
|--------|-----------------------------------------------|
| GET    | /api/v1/runs/recent                           |
| GET    | /api/v1/runs/{id}                             |
| PATCH  | /api/v1/runs/{id}                             |
| POST   | /api/v1/runs/{id}/quality-checks              |
| GET    | /api/v1/runs/{id}/quality-checks              |
| GET    | /api/v1/quality/summary                       |

## API examples

```bash
# List bronze-layer data sources
curl 'http://localhost:8080/api/v1/datasources?schema=bronze&page=0&size=20'

# Register a new data source
curl -X POST http://localhost:8080/api/v1/datasources \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "card_authorisations",
    "schemaName": "bronze",
    "sourceSystem": "card_processor",
    "owner": "data-platform",
    "classification": "CONFIDENTIAL",
    "description": "Real-time card authorisation events"
  }'

# Get upstream lineage for the customer_dim gold table
curl 'http://localhost:8080/api/v1/datasources/a1000000-0000-0000-0000-000000000004/lineage/upstream?maxDepth=5'

# Trace customer_id back through the pipeline graph
curl 'http://localhost:8080/api/v1/datasources/a1000000-0000-0000-0000-000000000004/columns/customer_id/trace?maxDepth=5'

# Start a new pipeline run
curl -X POST http://localhost:8080/api/v1/pipelines/b1000000-0000-0000-0000-000000000001/runs \
  -H 'Content-Type: application/json' \
  -d '{"metadata":{"triggered_by":"airflow_dag_xyz"}}'

# Mark run as successful with metrics
curl -X PATCH http://localhost:8080/api/v1/runs/<runId> \
  -H 'Content-Type: application/json' \
  -d '{"status":"SUCCESS","recordsRead":150000,"recordsWritten":149987}'

# Aggregate quality dashboard
curl http://localhost:8080/api/v1/quality/summary
```

## Architecture

```
HTTP request
    ↓
Controller   ← jakarta validation, OpenAPI annotations
    ↓
Service      ← @Transactional, business rules
    ↓
Repository   ← Spring Data JPA, JPQL queries
    ↓
PostgreSQL   ← Flyway-managed schema, custom ENUMs, JSONB
```

Five core entities model how a bank's data platform tracks pipeline metadata:

- `DataSource` — registered datasets/tables with classification + owner
- `Pipeline` — ETL/ELT job from one DataSource to another
- `PipelineRun` — execution history with metrics and JSONB extras
- `ColumnLineage` — column-level mappings + transformations per pipeline
- `QualityCheck` — DQ results linked to pipeline runs

See `docs/architecture.md` for more detail.

## Testing

```bash
# Unit and controller tests (no Docker required)
mvn test -Dtest='*ServiceTest,*ControllerTest'

# Full test suite — requires a running Docker daemon for Testcontainers
mvn verify
```

Coverage:

- Service unit tests with Mockito
- Controller tests with `@WebMvcTest` and MockMvc
- Repository tests with `@DataJpaTest` + Testcontainers PostgreSQL
- Integration test with full Spring context + Testcontainers — boots the
  bronze→silver→gold chain end-to-end and asserts the lineage graph

## Production considerations

The following are explicitly **not implemented** — they belong in a real
production system but are out of scope for this portfolio repo:

- Authentication and authorisation (Spring Security + JWT/OAuth2)
- Rate limiting and request throttling
- Caching (Redis) for hot lineage queries
- Event streaming (Kafka) for real-time lineage updates
- Graph database (Neo4j) for complex multi-hop lineage queries
- Tracing/observability (OpenTelemetry)
- Multi-tenancy

## License

MIT
