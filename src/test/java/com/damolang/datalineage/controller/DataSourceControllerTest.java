package com.damolang.datalineage.controller;

import com.damolang.datalineage.dto.request.CreateDataSourceRequest;
import com.damolang.datalineage.dto.response.DataSourceResponse;
import com.damolang.datalineage.entity.DataClassification;
import com.damolang.datalineage.exception.ResourceNotFoundException;
import com.damolang.datalineage.service.DataSourceService;
import com.damolang.datalineage.service.LineageService;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DataSourceController.class)
class DataSourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DataSourceService service;

    @MockBean
    private LineageService lineageService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Test
    void create_returns201() throws Exception {
        var request = new CreateDataSourceRequest(
                "transactions_raw", "bronze", "core_banking",
                "data-platform", DataClassification.CONFIDENTIAL, "Raw txns"
        );
        var response = new DataSourceResponse(
                UUID.randomUUID(), "transactions_raw", "bronze",
                "core_banking", "data-platform", DataClassification.CONFIDENTIAL,
                "Raw txns", LocalDateTime.now(), LocalDateTime.now()
        );

        when(service.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/datasources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("transactions_raw"))
                .andExpect(jsonPath("$.schemaName").value("bronze"))
                .andExpect(jsonPath("$.classification").value("CONFIDENTIAL"));
    }

    @Test
    void create_withBlankName_returns400() throws Exception {
        var request = new CreateDataSourceRequest("", "bronze", null, null, null, null);

        mockMvc.perform(post("/api/v1/datasources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void findById_whenMissing_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.findById(id)).thenThrow(new ResourceNotFoundException("DataSource", id));

        mockMvc.perform(get("/api/v1/datasources/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void delete_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/datasources/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_whenMissing_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("DataSource", id)).when(service).softDelete(id);

        mockMvc.perform(delete("/api/v1/datasources/{id}", id))
                .andExpect(status().isNotFound());
    }
}
