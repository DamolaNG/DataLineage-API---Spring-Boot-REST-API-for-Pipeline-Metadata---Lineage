package com.damolang.datalineage.controller;

import com.damolang.datalineage.dto.request.UpdateRunStatusRequest;
import com.damolang.datalineage.dto.response.PipelineRunResponse;
import com.damolang.datalineage.entity.RunStatus;
import com.damolang.datalineage.service.PipelineRunService;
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
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PipelineRunController.class)
class PipelineRunControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PipelineRunService service;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Test
    void start_returns201() throws Exception {
        UUID pipelineId = UUID.randomUUID();
        var response = new PipelineRunResponse(
                UUID.randomUUID(), pipelineId, "ingest", RunStatus.RUNNING,
                LocalDateTime.now(), null, 0L, 0L, null, Map.of()
        );
        when(service.start(eq(pipelineId), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/pipelines/{id}/runs", pipelineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RUNNING"));
    }

    @Test
    void updateStatus_setsSuccess() throws Exception {
        UUID runId = UUID.randomUUID();
        var request = new UpdateRunStatusRequest(
                RunStatus.SUCCESS, LocalDateTime.now(), 100L, 100L, null, null
        );
        var response = new PipelineRunResponse(
                runId, UUID.randomUUID(), "ingest", RunStatus.SUCCESS,
                LocalDateTime.now(), LocalDateTime.now(), 100L, 100L, null, Map.of()
        );
        when(service.updateStatus(eq(runId), any())).thenReturn(response);

        mockMvc.perform(patch("/api/v1/runs/{id}", runId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.recordsRead").value(100));
    }

    @Test
    void updateStatus_withNullStatus_returns400() throws Exception {
        UUID runId = UUID.randomUUID();
        String body = """
                {"status":null,"finishedAt":null,"recordsRead":0,"recordsWritten":0}
                """;

        mockMvc.perform(patch("/api/v1/runs/{id}", runId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
