package com.groot.service;

import com.groot.model.RcaSession;
import com.groot.repository.RcaSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 根因分析服务测试
 */
@ExtendWith(MockitoExtension.class)
class RootCauseAnalysisServiceTest {

    @Mock
    private RcaSessionRepository rcaSessionRepository;

    @InjectMocks
    private RootCauseAnalysisService rcaService;

    private RootCauseAnalysisService.RcaRequest testRequest;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testRequest = new RootCauseAnalysisService.RcaRequest(
            Set.of("service-a", "service-b"), 
            LocalDateTime.now()
        );
        testRequest.setCreatedBy("test-user");
    }

    @Test
    void testGetRcaSession() {
        // Mock会话查询
        RcaSession mockSession = new RcaSession();
        mockSession.setSessionId("test-session-id");
        mockSession.setStatus(RcaSession.SessionStatus.COMPLETED);
        when(rcaSessionRepository.findBySessionId("test-session-id")).thenReturn(Optional.of(mockSession));

        // 执行测试
        Optional<RcaSession> result = rcaService.getRcaSession("test-session-id");

        // 验证结果
        assertTrue(result.isPresent());
        assertEquals("test-session-id", result.get().getSessionId());
        assertEquals(RcaSession.SessionStatus.COMPLETED, result.get().getStatus());
    }

    @Test
    void testGetRcaSessionNotFound() {
        // Mock会话不存在
        when(rcaSessionRepository.findBySessionId("non-existent")).thenReturn(Optional.empty());

        // 执行测试
        Optional<RcaSession> result = rcaService.getRcaSession("non-existent");

        // 验证结果
        assertFalse(result.isPresent());
    }

    @Test
    void testRcaRequestCreation() {
        // 测试请求对象创建
        assertNotNull(testRequest);
        assertEquals(Set.of("service-a", "service-b"), testRequest.getInitialAlertServices());
        assertEquals("test-user", testRequest.getCreatedBy());
        assertNotNull(testRequest.getTriggerTime());
    }
}