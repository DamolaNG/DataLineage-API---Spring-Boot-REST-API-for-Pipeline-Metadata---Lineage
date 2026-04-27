CREATE TABLE pipelines (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(255) NOT NULL UNIQUE,
    description     TEXT,
    schedule        VARCHAR(50),
    owner           VARCHAR(100),
    source_id       UUID NOT NULL REFERENCES datasources(id),
    target_id       UUID NOT NULL REFERENCES datasources(id),
    created_at      TIMESTAMP NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_pipelines_owner ON pipelines(owner);
CREATE INDEX idx_pipelines_source ON pipelines(source_id);
CREATE INDEX idx_pipelines_target ON pipelines(target_id);
