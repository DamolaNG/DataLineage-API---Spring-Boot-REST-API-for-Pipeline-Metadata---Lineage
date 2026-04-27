CREATE TYPE check_type AS ENUM ('NOT_NULL', 'UNIQUE', 'RANGE', 'CUSTOM');

CREATE TABLE quality_checks (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pipeline_run_id     UUID NOT NULL REFERENCES pipeline_runs(id),
    datasource_id       UUID NOT NULL REFERENCES datasources(id),
    check_name          VARCHAR(255) NOT NULL,
    check_type          check_type NOT NULL,
    passed              BOOLEAN NOT NULL,
    records_checked     BIGINT NOT NULL DEFAULT 0,
    records_failed      BIGINT NOT NULL DEFAULT 0,
    executed_at         TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_qc_run ON quality_checks(pipeline_run_id);
CREATE INDEX idx_qc_datasource ON quality_checks(datasource_id);
