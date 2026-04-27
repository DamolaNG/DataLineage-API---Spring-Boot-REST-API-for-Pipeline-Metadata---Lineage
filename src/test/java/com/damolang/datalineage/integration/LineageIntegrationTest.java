package com.damolang.datalineage.integration;

import com.damolang.datalineage.dto.request.ColumnLineageBatchRequest;
import com.damolang.datalineage.dto.request.CreateDataSourceRequest;
import com.damolang.datalineage.dto.request.CreatePipelineRequest;
import com.damolang.datalineage.dto.response.DataSourceResponse;
import com.damolang.datalineage.dto.response.LineageGraphResponse;
import com.damolang.datalineage.dto.response.PipelineResponse;
import com.damolang.datalineage.entity.DataClassification;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class LineageIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void buildsBronzeSilverGoldChainAndQueriesUpstream() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        UUID bronze = createDataSource("bronze_test_" + uniq(), "bronze", DataClassification.CONFIDENTIAL);
        UUID silver = createDataSource("silver_test_" + uniq(), "silver", DataClassification.CONFIDENTIAL);
        UUID gold = createDataSource("gold_test_" + uniq(), "gold", DataClassification.INTERNAL);

        UUID p1 = createPipeline("bronze_to_silver_" + uniq(), bronze, silver);
        UUID p2 = createPipeline("silver_to_gold_" + uniq(), silver, gold);

        registerColumnLineage(p1, bronze, "raw_id", silver, "id", "direct");
        registerColumnLineage(p2, silver, "id", gold, "id", "direct");

        MvcResult result = mockMvc.perform(get("/api/v1/datasources/{id}/lineage/upstream", gold)
                        .param("maxDepth", "5"))
                .andExpect(status().isOk())
                .andReturn();

        LineageGraphResponse graph = objectMapper.readValue(
                result.getResponse().getContentAsString(), LineageGraphResponse.class);

        assertThat(graph.root().id()).isEqualTo(gold);
        assertThat(graph.nodes()).hasSize(2);
        assertThat(graph.nodes()).extracting(n -> n.id())
                .containsExactlyInAnyOrder(silver, bronze);
        assertThat(graph.edges()).hasSize(2);

        // Downstream from bronze should reach silver and gold
        MvcResult down = mockMvc.perform(get("/api/v1/datasources/{id}/lineage/downstream", bronze)
                        .param("maxDepth", "5"))
                .andExpect(status().isOk())
                .andReturn();
        LineageGraphResponse downstream = objectMapper.readValue(
                down.getResponse().getContentAsString(), LineageGraphResponse.class);
        assertThat(downstream.nodes()).hasSize(2);
    }

    private UUID createDataSource(String name, String schema, DataClassification cls) throws Exception {
        var req = new CreateDataSourceRequest(name, schema, "test_system", "test", cls, "test desc");
        MvcResult result = mockMvc.perform(post("/api/v1/datasources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), DataSourceResponse.class).id();
    }

    private UUID createPipeline(String name, UUID source, UUID target) throws Exception {
        var req = new CreatePipelineRequest(name, "desc", "manual", "test", source, target);
        MvcResult result = mockMvc.perform(post("/api/v1/pipelines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), PipelineResponse.class).id();
    }

    private void registerColumnLineage(UUID pipelineId, UUID srcDs, String srcCol,
                                       UUID tgtDs, String tgtCol, String transform) throws Exception {
        var req = new ColumnLineageBatchRequest(List.of(
                new ColumnLineageBatchRequest.Mapping(srcDs, srcCol, tgtDs, tgtCol, transform)
        ));
        MvcResult r = mockMvc.perform(post("/api/v1/pipelines/{id}/lineage", pipelineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        // Confirm at least one was registered
        @SuppressWarnings("unchecked")
        var list = (List<Object>) objectMapper.readValue(
                r.getResponse().getContentAsString(), new TypeReference<List<Object>>() {});
        assertThat(list).isNotEmpty();
    }

    private static String uniq() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
