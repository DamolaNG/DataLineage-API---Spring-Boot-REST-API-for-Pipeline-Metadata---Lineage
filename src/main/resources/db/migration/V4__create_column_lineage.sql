CREATE TABLE column_lineage (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pipeline_id             UUID NOT NULL REFERENCES pipelines(id),
    source_datasource_id    UUID NOT NULL REFERENCES datasources(id),
    source_column           VARCHAR(255) NOT NULL,
    target_datasource_id    UUID NOT NULL REFERENCES datasources(id),
    target_column           VARCHAR(255) NOT NULL,
    transformation          VARCHAR(500) DEFAULT 'direct'
);

CREATE INDEX idx_lineage_pipeline ON column_lineage(pipeline_id);
CREATE INDEX idx_lineage_source ON column_lineage(source_datasource_id);
CREATE INDEX idx_lineage_target ON column_lineage(target_datasource_id);
