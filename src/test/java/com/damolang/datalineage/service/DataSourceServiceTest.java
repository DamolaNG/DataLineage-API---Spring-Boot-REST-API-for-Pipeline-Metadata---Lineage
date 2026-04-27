package com.damolang.datalineage.service;

import com.damolang.datalineage.dto.request.CreateDataSourceRequest;
import com.damolang.datalineage.entity.DataClassification;
import com.damolang.datalineage.entity.DataSource;
import com.damolang.datalineage.exception.DuplicateResourceException;
import com.damolang.datalineage.exception.ResourceNotFoundException;
import com.damolang.datalineage.mapper.DataSourceMapper;
import com.damolang.datalineage.repository.DataSourceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataSourceServiceTest {

    @Mock
    private DataSourceRepository repository;

    @InjectMocks
    private DataSourceService service;

    @Test
    void create_savesAndReturnsResponse() {
        var request = new CreateDataSourceRequest(
                "transactions_raw", "bronze", "core_banking",
                "data-platform", DataClassification.CONFIDENTIAL, "Raw txns"
        );
        var entity = DataSourceMapper.toEntity(request);
        entity.setId(UUID.randomUUID());

        when(repository.findByNameAndSchemaNameAndDeletedFalse("transactions_raw", "bronze"))
                .thenReturn(Optional.empty());
        when(repository.save(any(DataSource.class))).thenReturn(entity);

        var response = service.create(request);

        assertThat(response.name()).isEqualTo("transactions_raw");
        assertThat(response.classification()).isEqualTo(DataClassification.CONFIDENTIAL);
        verify(repository).save(any(DataSource.class));
    }

    @Test
    void create_whenDuplicate_throws() {
        var request = new CreateDataSourceRequest(
                "transactions_raw", "bronze", null, null, null, null
        );
        when(repository.findByNameAndSchemaNameAndDeletedFalse("transactions_raw", "bronze"))
                .thenReturn(Optional.of(new DataSource()));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void findById_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(repository.findByIdAndDeletedFalse(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void softDelete_marksDeletedAndSaves() {
        UUID id = UUID.randomUUID();
        DataSource ds = new DataSource();
        ds.setId(id);
        ds.setDeleted(false);
        when(repository.findByIdAndDeletedFalse(id)).thenReturn(Optional.of(ds));
        when(repository.save(any(DataSource.class))).thenReturn(ds);

        service.softDelete(id);

        assertThat(ds.getDeleted()).isTrue();
        verify(repository).save(ds);
    }
}
