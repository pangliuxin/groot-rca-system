package com.groot.controller;

import com.groot.common.ApiResponse;
import com.groot.dto.RcaRequestDto;
import com.groot.exception.ResourceNotFoundException;
import com.groot.model.RcaResult;
import com.groot.model.RcaSession;
import com.groot.service.RootCauseAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 根因分析控制器
 * 提供根因分析相关的REST API
 */
@RestController
@RequestMapping("/api/rca")
@CrossOrigin(origins = "*")
@Validated
public class RootCauseAnalysisController {

    private static final Logger logger = LoggerFactory.getLogger(RootCauseAnalysisController.class);

    @Autowired
    private RootCauseAnalysisService rcaService;

    /**
     * 执行根因分析（同步）
     */
    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<RootCauseAnalysisService.RcaResponse>> analyzeRootCause(@Valid @RequestBody RcaRequestDto request) {
        logger.info("Starting root cause analysis for services: {}", request.getInitialAlertServices());
        
        // 转换请求
        RootCauseAnalysisService.RcaRequest rcaRequest = new RootCauseAnalysisService.RcaRequest(
            request.getInitialAlertServices(),
            request.getTriggerTime() != null ? request.getTriggerTime() : LocalDateTime.now()
        );
        rcaRequest.setCreatedBy(request.getCreatedBy());
        
        // 执行分析
        RootCauseAnalysisService.RcaResponse response = rcaService.performRootCauseAnalysis(rcaRequest);
        
        logger.info("Root cause analysis completed. Session ID: {}", response.getSessionId());
        return ResponseEntity.ok(ApiResponse.success("根因分析完成", response));
    }

    /**
     * 异步执行根因分析
     */
    @PostMapping("/analyze-async")
    public ResponseEntity<ApiResponse<String>> performRootCauseAnalysisAsync(@Valid @RequestBody RcaRequestDto requestDto) {
        logger.info("Starting async root cause analysis for services: {}", requestDto.getInitialAlertServices());

        // 转换请求
        RootCauseAnalysisService.RcaRequest request = new RootCauseAnalysisService.RcaRequest(
            requestDto.getInitialAlertServices(), 
            requestDto.getTriggerTime() != null ? requestDto.getTriggerTime() : LocalDateTime.now()
        );
        request.setCreatedBy(requestDto.getCreatedBy());

        // 异步执行分析
        String sessionId = rcaService.performRootCauseAnalysisAsync(request);

        return ResponseEntity.ok(ApiResponse.success("异步根因分析已启动", sessionId));
    }

    /**
     * 获取分析会话信息
     */
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<ApiResponse<RcaSession>> getRcaSession(@PathVariable String sessionId) {
        Optional<RcaSession> session = rcaService.getRcaSession(sessionId);
        if (session.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("获取会话信息成功", session.get()));
        } else {
            throw new ResourceNotFoundException("RcaSession", sessionId);
        }
    }

    /**
     * 获取分析结果
     */
    @GetMapping("/results/{sessionId}")
    public ResponseEntity<ApiResponse<List<RcaResult>>> getRcaResults(@PathVariable String sessionId) {
        List<RcaResult> results = rcaService.getRcaResults(sessionId);
        return ResponseEntity.ok(ApiResponse.success("获取分析结果成功", results));
    }

    /**
     * 获取Top-K分析结果
     */
    @GetMapping("/results/{sessionId}/top/{k}")
    public ResponseEntity<ApiResponse<List<RcaResult>>> getTopKResults(
            @PathVariable String sessionId, 
            @PathVariable @Min(1) @Max(100) int k) {
        List<RcaResult> results = rcaService.getTopKResults(sessionId, k);
        return ResponseEntity.ok(ApiResponse.success("获取Top-" + k + "结果成功", results));
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("系统运行正常", "Groot RCA System is running"));
    }

    /**
     * 系统信息
     */
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("system", "Groot Root Cause Analysis System");
        info.put("version", "1.0.0");
        info.put("description", "Event-graph-based approach for root cause analysis in industrial settings");
        info.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(ApiResponse.success("获取系统信息成功", info));
    }
}