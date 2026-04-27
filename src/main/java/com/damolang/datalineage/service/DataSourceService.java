package com.damolang.datalineage.service;

import com.damolang.datalineage.dto.request.CreateDataSourceRequest;
import com.damolang.datalineage.dto.response.DataSourceResponse;
import com.damolang.datalineage.entity.DataClassification;
import com.damolang.datalineage.entity.DataSource;
import com.damolang.datalineage.exception.DuplicateResourceException;
import com.damolang.datalineage.exception.ResourceNotFoundException;
import com.damolang.datalineage.mapper.DataSourceMapper;
import com.damolang.datalineage.repository.DataSourceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class DataSourceService {

    private final DataSourceRepository repository;

    public DataSourceService(DataSourceRepository repository) {
        this.repository = repository;
    }

    public DataSourceResponse create(CreateDataSourceRequest request) {
        repository.findByNameAndSchemaNameAndDeletedFalse(request.name(), request.schemaName())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "DataSource already exists with name '" + request.name()
                                    + "' in schema '" + request.schemaName() + "'");
                });
        DataSource entity = DataSourceMapper.toEntity(request);
        DataSource saved = repository.save(entity);
        return DataSourceMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<DataSourceResponse> findAll(
            String schema, String owner, DataClassification classification, Pageable pageable) {
        return repository.findFiltered(schema, owner, classification, pageable)
                .map(DataSourceMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public DataSourceResponse findById(UUID id) {
        return DataSourceMapper.toResponse(loadActive(id));
    }

    @Transactional(readOnly = true)
    public DataSource loadActive(UUID id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("DataSource", id));
    }

    public DataSourceResponse update(UUID id, CreateDataSourceRequest request) {
        DataSource ds = loadActive(id);
        ds.setName(request.name());
        ds.setSchemaName(request.schemaName());
        ds.setSourceSystem(request.sourceSystem());
        ds.setOwner(request.owner());
        if (request.classification() != null) {
            ds.setClassification(request.classification());
        }
        ds.setDescription(request.description());
        return DataSourceMapper.toResponse(repository.save(ds));
    }

    public void softDelete(UUID id) {
        DataSource ds = loadActive(id);
        ds.setDeleted(true);
        repository.save(ds);
    }
}
