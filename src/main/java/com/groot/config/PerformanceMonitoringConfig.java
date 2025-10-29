package com.groot.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 性能监控配置
 * 使用AOP监控关键方法的执行时间
 */
@Aspect
@Configuration
@EnableAspectJAutoProxy
public class PerformanceMonitoringConfig {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceMonitoringConfig.class);

    /**
     * 监控根因分析服务的方法执行时间
     */
    @Around("execution(* com.groot.service.RootCauseAnalysisService.*(..))")
    public Object monitorRcaServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorMethodExecution(joinPoint, "RCA-Service");
    }

    /**
     * 监控GrootRank算法的方法执行时间
     */
    @Around("execution(* com.groot.algorithm.GrootRankAlgorithm.*(..))")
    public Object monitorGrootRankMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorMethodExecution(joinPoint, "GrootRank-Algorithm");
    }

    /**
     * 监控事件图构建器的方法执行时间
     */
    @Around("execution(* com.groot.algorithm.EventGraphBuilder.*(..))")
    public Object monitorEventGraphMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorMethodExecution(joinPoint, "EventGraph-Builder");
    }

    /**
     * 监控控制器的方法执行时间
     */
    @Around("execution(* com.groot.controller.*.*(..))")
    public Object monitorControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorMethodExecution(joinPoint, "Controller");
    }

    /**
     * 通用方法执行时间监控
     */
    private Object monitorMethodExecution(ProceedingJoinPoint joinPoint, String component) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 记录执行时间
            if (executionTime > 1000) {
                logger.warn("[{}] {}.{} 执行时间较长: {}ms", component, className, methodName, executionTime);
            } else if (executionTime > 100) {
                logger.info("[{}] {}.{} 执行时间: {}ms", component, className, methodName, executionTime);
            } else {
                logger.debug("[{}] {}.{} 执行时间: {}ms", component, className, methodName, executionTime);
            }
            
            return result;
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("[{}] {}.{} 执行失败，耗时: {}ms, 错误: {}", 
                        component, className, methodName, executionTime, e.getMessage());
            throw e;
        }
    }
}