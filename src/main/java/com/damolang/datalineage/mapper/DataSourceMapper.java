package com.damolang.datalineage.mapper;

import com.damolang.datalineage.dto.request.CreateDataSourceRequest;
import com.damolang.datalineage.dto.response.DataSourceResponse;
import com.damolang.datalineage.entity.DataClassification;
import com.damolang.datalineage.entity.DataSource;

public final class DataSourceMapper {

    private DataSourceMapper() {}

    public static DataSource toEntity(CreateDataSourceRequest request) {
        DataSource ds = new DataSource();
        ds.setName(request.name());
        ds.setSchemaName(request.schemaName());
        ds.setSourceSystem(request.sourceSystem());
        ds.setOwner(request.owner());
        ds.setClassification(
                request.classification() != null ? request.classification() : DataClassification.INTERNAL
        );
        ds.setDescription(request.description());
        return ds;
    }

    public static DataSourceResponse toResponse(DataSource ds) {
        return new DataSourceResponse(
                ds.getId(),
                ds.getName(),
                ds.getSchemaName(),
                ds.getSourceSystem(),
                ds.getOwner(),
                ds.getClassification(),
                ds.getDescription(),
                ds.getCreatedAt(),
                ds.getUpdatedAt()
        );
    }
}
