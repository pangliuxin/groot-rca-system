package com.groot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.groot.dto.RcaRequestDto;
import com.groot.service.RootCauseAnalysisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 根因分析控制器测试
 */
@WebMvcTest(RootCauseAnalysisController.class)
class RootCauseAnalysisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RootCauseAnalysisService rcaService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testAnalyzeRootCause() throws Exception {
        // 准备测试数据
        RcaRequestDto request = new RcaRequestDto();
        request.setInitialAlertServices(Set.of("service-a", "service-b"));
        request.setTriggerTime(LocalDateTime.now());
        request.setCreatedBy("test-user");

        // Mock服务响应
        RootCauseAnalysisService.RcaResponse mockResponse = new RootCauseAnalysisService.RcaResponse("test-session-id");
        when(rcaService.performRootCauseAnalysis(any())).thenReturn(mockResponse);

        // 执行测试
        mockMvc.perform(post("/api/rca/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("根因分析完成"))
                .andExpect(jsonPath("$.data.sessionId").value("test-session-id"));
    }

    @Test
    void testAnalyzeRootCauseWithInvalidRequest() throws Exception {
        // 准备无效测试数据
        RcaRequestDto request = new RcaRequestDto();
        // 缺少必需字段

        // 执行测试
        mockMvc.perform(post("/api/rca/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/rca/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("系统运行正常"));
    }

    @Test
    void testGetSystemInfo() throws Exception {
        mockMvc.perform(get("/api/rca/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.system").value("Groot Root Cause Analysis System"));
    }

    @Test
    void testGetTopKResultsWithInvalidK() throws Exception {
        mockMvc.perform(get("/api/rca/results/test-session/top/0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/rca/results/test-session/top/101"))
                .andExpect(status().isBadRequest());
    }
}