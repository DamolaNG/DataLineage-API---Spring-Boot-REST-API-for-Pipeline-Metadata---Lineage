CREATE TYPE data_classification AS ENUM ('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'RESTRICTED');

CREATE TABLE datasources (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(255) NOT NULL,
    schema_name     VARCHAR(100) NOT NULL,
    source_system   VARCHAR(100),
    owner           VARCHAR(100),
    classification  data_classification NOT NULL DEFAULT 'INTERNAL',
    description     TEXT,
    deleted         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE(name, schema_name)
);

CREATE INDEX idx_datasources_schema ON datasources(schema_name);
CREATE INDEX idx_datasources_owner ON datasources(owner);
