package com.damolang.datalineage.repository;

import com.damolang.datalineage.entity.DataClassification;
import com.damolang.datalineage.entity.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ActiveProfiles("test")
class DataSourceRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    private DataSourceRepository repository;

    @Test
    void seedDataIsLoaded() {
        var page = repository.findFiltered(null, null, null, PageRequest.of(0, 100));
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(7);
    }

    @Test
    void findFiltered_filtersBySchema() {
        var page = repository.findFiltered("bronze", null, null, PageRequest.of(0, 100));
        assertThat(page.getContent()).allMatch(d -> d.getSchemaName().equals("bronze"));
    }

    @Test
    void findFiltered_filtersByOwner() {
        var page = repository.findFiltered(null, "compliance", null, PageRequest.of(0, 100));
        assertThat(page.getContent()).allMatch(d -> "compliance".equals(d.getOwner()));
    }

    @Test
    void findFiltered_filtersByClassification() {
        var page = repository.findFiltered(null, null, DataClassification.RESTRICTED, PageRequest.of(0, 100));
        assertThat(page.getContent())
                .allMatch(d -> d.getClassification() == DataClassification.RESTRICTED);
    }

    @Test
    void persistAndFetchEnumColumn() {
        DataSource ds = new DataSource();
        ds.setName("test_persist_" + UUID.randomUUID());
        ds.setSchemaName("test");
        ds.setClassification(DataClassification.RESTRICTED);
        repository.save(ds);
        repository.flush();

        var found = repository.findByIdAndDeletedFalse(ds.getId()).orElseThrow();
        assertThat(found.getClassification()).isEqualTo(DataClassification.RESTRICTED);
    }

    @Test
    void softDelete_excludesFromQueries() {
        DataSource ds = new DataSource();
        ds.setName("to_be_deleted_" + UUID.randomUUID());
        ds.setSchemaName("test");
        ds.setClassification(DataClassification.INTERNAL);
        repository.save(ds);
        ds.setDeleted(true);
        repository.save(ds);
        repository.flush();

        assertThat(repository.findByIdAndDeletedFalse(ds.getId())).isEmpty();
    }
}
