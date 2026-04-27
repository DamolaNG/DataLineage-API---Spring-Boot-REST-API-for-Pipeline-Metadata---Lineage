CREATE TYPE run_status AS ENUM ('RUNNING', 'SUCCESS', 'FAILED', 'CANCELLED');

CREATE TABLE pipeline_runs (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pipeline_id     UUID NOT NULL REFERENCES pipelines(id),
    status          run_status NOT NULL DEFAULT 'RUNNING',
    started_at      TIMESTAMP NOT NULL DEFAULT now(),
    finished_at     TIMESTAMP,
    records_read    BIGINT DEFAULT 0,
    records_written BIGINT DEFAULT 0,
    error_message   TEXT,
    metadata        JSONB DEFAULT '{}'::jsonb
);

CREATE INDEX idx_runs_pipeline ON pipeline_runs(pipeline_id);
CREATE INDEX idx_runs_status ON pipeline_runs(status);
CREATE INDEX idx_runs_started ON pipeline_runs(started_at DESC);
