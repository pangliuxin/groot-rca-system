package com.groot;

import com.groot.service.RootCauseAnalysisService;
import com.groot.util.TestDataGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Groot根因分析系统集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
class GrootRcaApplicationTests {

    @Autowired
    private RootCauseAnalysisService rcaService;

    @Autowired
    private TestDataGenerator testDataGenerator;

    @Test
    void contextLoads() {
        // 验证Spring上下文加载成功
        assertNotNull(rcaService);
        assertNotNull(testDataGenerator);
    }

    @Test
    void testRootCauseAnalysis() {
        // 创建测试请求
        RootCauseAnalysisService.RcaRequest request = new RootCauseAnalysisService.RcaRequest(
            Set.of("Checkout", "Service-A"), 
            LocalDateTime.now()
        );
        request.setCreatedBy("test");

        // 执行根因分析
        RootCauseAnalysisService.RcaResponse response = rcaService.performRootCauseAnalysis(request);

        // 验证响应
        assertNotNull(response);
        assertNotNull(response.getSessionId());
        System.out.println("测试完成，会话ID: " + response.getSessionId());
        System.out.println("分析状态: " + response.getStatus());
        System.out.println("执行时间: " + response.getExecutionTimeMs() + "ms");
    }
}