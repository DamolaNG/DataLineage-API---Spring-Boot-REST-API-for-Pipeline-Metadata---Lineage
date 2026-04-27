# API guide

A practical walkthrough of the endpoints you'll hit most. All examples assume
the API runs on `http://localhost:8080`.

## Authentication

None. This is intentionally a portfolio project — no Spring Security, no JWT.
Add an auth layer before deploying anywhere shared.

## Pagination

List endpoints return Spring Data's pagination shape, normalised into
`PagedResponse`:

```json
{
  "content": [...],
  "page": 0,
  "size": 20,
  "totalElements": 7,
  "totalPages": 1,
  "last": true
}
```

Pass `?page=N&size=M&sort=field,asc` to control.

## Error responses (RFC 7807)

```json
{
  "type": "about:blank",
  "title": "Resource Not Found",
  "status": 404,
  "detail": "DataSource not found with id: 1234...",
  "timestamp": "2026-04-27T10:00:00Z"
}
```

Validation errors include an `errors` array of `field: message` strings.

## Common flows

### 1. Register a data source

```bash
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
```

201 Created with the new id. Re-posting the same `(name, schemaName)` pair
returns 409 Conflict.

### 2. Connect two data sources with a pipeline

```bash
curl -X POST http://localhost:8080/api/v1/pipelines \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "ingest_card_authorisations",
    "description": "Stream card auths into bronze",
    "schedule": "* * * * *",
    "owner": "data-platform",
    "sourceId": "<bronze datasource id>",
    "targetId": "<silver datasource id>"
  }'
```

### 3. Record a pipeline run from your scheduler

```bash
# Start the run
RUN_ID=$(curl -s -X POST \
  http://localhost:8080/api/v1/pipelines/<pipelineId>/runs \
  -H 'Content-Type: application/json' \
  -d '{"metadata":{"airflow_dag_run":"2026-04-27T02:00:00"}}' \
  | jq -r .id)

# ... ETL job runs ...

# Mark it done with final metrics
curl -X PATCH http://localhost:8080/api/v1/runs/$RUN_ID \
  -H 'Content-Type: application/json' \
  -d '{
    "status": "SUCCESS",
    "recordsRead": 150000,
    "recordsWritten": 149987
  }'
```

### 4. Submit quality checks for the run

```bash
curl -X POST http://localhost:8080/api/v1/runs/$RUN_ID/quality-checks \
  -H 'Content-Type: application/json' \
  -d '{
    "checks": [
      {
        "datasourceId": "<datasource id>",
        "checkName": "not_null_card_id",
        "checkType": "NOT_NULL",
        "passed": true,
        "recordsChecked": 149987,
        "recordsFailed": 0
      },
      {
        "datasourceId": "<datasource id>",
        "checkName": "valid_currency_iso",
        "checkType": "CUSTOM",
        "passed": false,
        "recordsChecked": 149987,
        "recordsFailed": 12
      }
    ]
  }'
```

### 5. Register column lineage

```bash
curl -X POST http://localhost:8080/api/v1/pipelines/<pipelineId>/lineage \
  -H 'Content-Type: application/json' \
  -d '{
    "mappings": [
      {
        "sourceDatasourceId": "<bronze>",
        "sourceColumn": "raw_card_id",
        "targetDatasourceId": "<silver>",
        "targetColumn": "card_id",
        "transformation": "UPPER(TRIM(raw_card_id))"
      }
    ]
  }'
```

### 6. Trace a column to its origin

```bash
curl 'http://localhost:8080/api/v1/datasources/<gold-id>/columns/customer_id/trace?maxDepth=5'
```

Returns each `(pipeline, source datasource, source column, transformation)`
hop walking back upstream.

### 7. View the upstream graph

```bash
curl 'http://localhost:8080/api/v1/datasources/<gold-id>/lineage/upstream?maxDepth=5'
```

Response includes `root`, `nodes`, and `edges` suitable for plugging into a
graph visualisation library.

### 8. Quality dashboard

```bash
curl http://localhost:8080/api/v1/quality/summary
```

Returns total checks, total passed/failed, overall pass rate, and a
per-data-source breakdown.

## Tips

- All ids are UUIDs (string) in JSON.
- Timestamps are ISO-8601 with no zone (`LocalDateTime`); the JVM is configured
  with `hibernate.jdbc.time_zone: UTC` so the database stores UTC consistently.
- The PATCH endpoint on a run merges JSONB `metadata` rather than replacing it.
