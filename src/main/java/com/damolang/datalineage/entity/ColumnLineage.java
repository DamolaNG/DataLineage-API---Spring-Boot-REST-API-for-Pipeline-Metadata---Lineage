package com.damolang.datalineage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "column_lineage")
public class ColumnLineage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pipeline_id", nullable = false)
    private Pipeline pipeline;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_datasource_id", nullable = false)
    private DataSource sourceDatasource;

    @Column(name = "source_column", nullable = false)
    private String sourceColumn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "target_datasource_id", nullable = false)
    private DataSource targetDatasource;

    @Column(name = "target_column", nullable = false)
    private String targetColumn;

    @Column
    private String transformation = "direct";

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Pipeline getPipeline() { return pipeline; }
    public void setPipeline(Pipeline pipeline) { this.pipeline = pipeline; }

    public DataSource getSourceDatasource() { return sourceDatasource; }
    public void setSourceDatasource(DataSource sourceDatasource) { this.sourceDatasource = sourceDatasource; }

    public String getSourceColumn() { return sourceColumn; }
    public void setSourceColumn(String sourceColumn) { this.sourceColumn = sourceColumn; }

    public DataSource getTargetDatasource() { return targetDatasource; }
    public void setTargetDatasource(DataSource targetDatasource) { this.targetDatasource = targetDatasource; }

    public String getTargetColumn() { return targetColumn; }
    public void setTargetColumn(String targetColumn) { this.targetColumn = targetColumn; }

    public String getTransformation() { return transformation; }
    public void setTransformation(String transformation) { this.transformation = transformation; }
}
