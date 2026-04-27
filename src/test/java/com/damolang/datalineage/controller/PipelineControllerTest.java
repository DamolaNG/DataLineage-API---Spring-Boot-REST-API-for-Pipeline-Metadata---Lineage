package com.damolang.datalineage.controller;

import com.damolang.datalineage.dto.request.CreatePipelineRequest;
import com.damolang.datalineage.dto.response.PipelineResponse;
import com.damolang.datalineage.service.PipelineService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PipelineController.class)
class PipelineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PipelineService service;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Test
    void create_returns201WithSourceTargetSummary() throws Exception {
        UUID sourceId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        var request = new CreatePipelineRequest(
                "ingest_transactions_daily", "desc", "0 2 * * *",
                "data-platform", sourceId, targetId
        );

        var response = new PipelineResponse(
                UUID.randomUUID(),
                "ingest_transactions_daily", "desc", "0 2 * * *", "data-platform",
                new PipelineResponse.DataSourceSummary(sourceId, "transactions_raw", "bronze"),
                new PipelineResponse.DataSourceSummary(targetId, "transactions_cleansed", "silver"),
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(service.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/pipelines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("ingest_transactions_daily"))
                .andExpect(jsonPath("$.source.name").value("transactions_raw"))
                .andExpect(jsonPath("$.target.schemaName").value("silver"));
    }

    @Test
    void create_withMissingSourceId_returns400() throws Exception {
        UUID targetId = UUID.randomUUID();
        String body = """
                {"name":"p","description":null,"schedule":null,"owner":null,
                 "sourceId":null,"targetId":"%s"}
                """.formatted(targetId);

        mockMvc.perform(post("/api/v1/pipelines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
