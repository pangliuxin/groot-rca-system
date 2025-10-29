package com.groot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Groot根因分析系统主启动类
 * 
 * 基于论文: "Groot: An Event-graph-based Approach for Root Cause Analysis in Industrial Settings"
 * 实现事件图构建和根因分析功能
 * 
 * @author Groot Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableAsync
@EnableTransactionManagement
public class GrootRcaApplication {

    public static void main(String[] args) {
        SpringApplication.run(GrootRcaApplication.class, args);
    }
}