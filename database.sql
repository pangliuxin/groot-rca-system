-- Groot根因分析系统数据库设计
-- 基于论文中的数据结构和算法要求

-- 1. 服务信息表
CREATE TABLE services (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    service_name VARCHAR(255) NOT NULL UNIQUE,
    service_type VARCHAR(100),
    tech_stack VARCHAR(100),
    data_center VARCHAR(50),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_service_name (service_name),
    INDEX idx_data_center (data_center)
);

-- 2. 服务依赖关系表
CREATE TABLE service_dependencies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source_service_id BIGINT NOT NULL,
    target_service_id BIGINT NOT NULL,
    dependency_type VARCHAR(50) DEFAULT 'SERVICE_CALL',
    weight DECIMAL(3,2) DEFAULT 1.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (source_service_id) REFERENCES services(id) ON DELETE CASCADE,
    FOREIGN KEY (target_service_id) REFERENCES services(id) ON DELETE CASCADE,
    UNIQUE KEY uk_service_dependency (source_service_id, target_service_id),
    INDEX idx_source_service (source_service_id),
    INDEX idx_target_service (target_service_id)
);

-- 3. 事件类型定义表
CREATE TABLE event_types (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    category ENUM('PERFORMANCE_METRICS', 'STATUS_LOGS', 'DEVELOPER_ACTIVITIES') NOT NULL,
    lookback_period_minutes INT NOT NULL DEFAULT 60,
    detection_technique VARCHAR(100),
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_name (name)
);

-- 4. 事件类型属性定义表
CREATE TABLE event_type_properties (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_type_id BIGINT NOT NULL,
    property_name VARCHAR(100) NOT NULL,
    property_type ENUM('STRING', 'INTEGER', 'FLOAT', 'BOOLEAN', 'TIMESTAMP') NOT NULL,
    is_required BOOLEAN DEFAULT FALSE,
    default_value TEXT,
    description TEXT,
    FOREIGN KEY (event_type_id) REFERENCES event_types(id) ON DELETE CASCADE,
    UNIQUE KEY uk_event_type_property (event_type_id, property_name),
    INDEX idx_event_type (event_type_id)
);

-- 5. 事件实例表
CREATE TABLE events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    service_id BIGINT NOT NULL,
    event_type_id BIGINT NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    confidence_score DECIMAL(3,2) DEFAULT 1.0,
    raw_data JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    FOREIGN KEY (event_type_id) REFERENCES event_types(id) ON DELETE CASCADE,
    INDEX idx_service_time (service_id, start_time),
    INDEX idx_event_type_time (event_type_id, start_time),
    INDEX idx_start_time (start_time),
    INDEX idx_severity (severity)
);

-- 6. 事件属性值表
CREATE TABLE event_properties (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    property_name VARCHAR(100) NOT NULL,
    property_value TEXT,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    UNIQUE KEY uk_event_property (event_id, property_name),
    INDEX idx_event_id (event_id),
    INDEX idx_property_name (property_name)
);

-- 7. 因果规则表
CREATE TABLE causality_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_name VARCHAR(200) NOT NULL UNIQUE,
    target_type ENUM('STATIC', 'DYNAMIC') NOT NULL DEFAULT 'STATIC',
    source_event_type_id BIGINT NOT NULL,
    target_event_type_id BIGINT NOT NULL,
    direction ENUM('CAUSES', 'CAUSED_BY') NOT NULL DEFAULT 'CAUSES',
    target_service ENUM('SELF', 'UPSTREAM', 'DOWNSTREAM', 'SPECIFIC') NOT NULL DEFAULT 'SELF',
    specific_service_name VARCHAR(255),
    condition_expression TEXT,
    weight DECIMAL(3,2) DEFAULT 1.0,
    is_active BOOLEAN DEFAULT TRUE,
    priority INT DEFAULT 0,
    created_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (source_event_type_id) REFERENCES event_types(id),
    FOREIGN KEY (target_event_type_id) REFERENCES event_types(id),
    INDEX idx_source_event_type (source_event_type_id),
    INDEX idx_target_event_type (target_event_type_id),
    INDEX idx_target_type (target_type),
    INDEX idx_is_active (is_active)
);

-- 8. 事件因果链接表
CREATE TABLE event_causality_links (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source_event_id BIGINT NOT NULL,
    target_event_id BIGINT NOT NULL,
    rule_id BIGINT NOT NULL,
    weight DECIMAL(3,2) DEFAULT 1.0,
    confidence DECIMAL(3,2) DEFAULT 1.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (source_event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (target_event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (rule_id) REFERENCES causality_rules(id),
    UNIQUE KEY uk_event_causality (source_event_id, target_event_id),
    INDEX idx_source_event (source_event_id),
    INDEX idx_target_event (target_event_id),
    INDEX idx_rule_id (rule_id)
);

-- 9. 根因分析会话表
CREATE TABLE rca_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(100) NOT NULL UNIQUE,
    initial_alert_services JSON NOT NULL,
    trigger_time TIMESTAMP NOT NULL,
    analysis_start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    analysis_end_time TIMESTAMP,
    status ENUM('RUNNING', 'COMPLETED', 'FAILED') DEFAULT 'RUNNING',
    total_events_count INT DEFAULT 0,
    total_services_count INT DEFAULT 0,
    execution_time_ms BIGINT,
    created_by VARCHAR(100),
    INDEX idx_session_id (session_id),
    INDEX idx_trigger_time (trigger_time),
    INDEX idx_status (status)
);

-- 10. 根因分析结果表
CREATE TABLE rca_results (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(100) NOT NULL,
    event_id BIGINT NOT NULL,
    rank_position INT NOT NULL,
    groot_rank_score DECIMAL(10,8) NOT NULL,
    access_distance INT,
    historical_frequency DECIMAL(5,4),
    final_score DECIMAL(10,8) NOT NULL,
    is_root_cause BOOLEAN DEFAULT FALSE,
    explanation TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    INDEX idx_session_id (session_id),
    INDEX idx_rank_position (rank_position),
    INDEX idx_final_score (final_score DESC),
    UNIQUE KEY uk_session_event (session_id, event_id)
);

-- 11. 历史根因统计表
CREATE TABLE root_cause_statistics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_type_id BIGINT NOT NULL,
    trigger_condition VARCHAR(500),
    occurrence_count INT DEFAULT 1,
    success_count INT DEFAULT 0,
    frequency DECIMAL(5,4) DEFAULT 0.0,
    last_occurrence TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (event_type_id) REFERENCES event_types(id),
    UNIQUE KEY uk_event_type_condition (event_type_id, trigger_condition(255)),
    INDEX idx_event_type (event_type_id),
    INDEX idx_frequency (frequency DESC)
);

-- 12. 系统配置表
CREATE TABLE system_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT NOT NULL,
    config_type ENUM('STRING', 'INTEGER', 'FLOAT', 'BOOLEAN', 'JSON') DEFAULT 'STRING',
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_config_key (config_key),
    INDEX idx_is_active (is_active)
);

-- 插入默认配置
INSERT INTO system_configs (config_key, config_value, config_type, description) VALUES
('dependency_graph_radius', '2', 'INTEGER', '服务依赖图构建半径'),
('pagerank_alpha', '0.85', 'FLOAT', 'PageRank算法阻尼系数'),
('pagerank_max_iterations', '100', 'INTEGER', 'PageRank算法最大迭代次数'),
('dangling_node_factor', '0.5', 'FLOAT', '悬空节点个性化因子'),
('default_event_lookback_minutes', '60', 'INTEGER', '默认事件回溯时间(分钟)'),
('min_confidence_threshold', '0.6', 'FLOAT', '最小置信度阈值');

-- 插入示例事件类型
INSERT INTO event_types (name, category, lookback_period_minutes, detection_technique, description) VALUES
('High_CPU_Usage', 'PERFORMANCE_METRICS', 30, 'Rule-based', 'CPU使用率异常'),
('Latency_Spike', 'PERFORMANCE_METRICS', 60, 'Statistical Model', '延迟峰值'),
('TPS_Spike', 'PERFORMANCE_METRICS', 60, 'Statistical Model', 'TPS峰值'),
('High_GC_Overhead', 'PERFORMANCE_METRICS', 30, 'Rule-based', 'GC开销过高'),
('Database_Anomaly', 'PERFORMANCE_METRICS', 120, 'ML Model', '数据库异常'),
('WebAPI_Error', 'STATUS_LOGS', 30, 'Statistical Model', 'Web API错误'),
('Internal_Error', 'STATUS_LOGS', 30, 'Statistical Model', '内部错误'),
('ServiceClient_Error', 'STATUS_LOGS', 30, 'Statistical Model', '服务客户端错误'),
('Bad_Host', 'STATUS_LOGS', 60, 'ML Model', '主机异常'),
('Code_Deployment', 'DEVELOPER_ACTIVITIES', 180, 'De Facto', '代码部署'),
('Configuration_Change', 'DEVELOPER_ACTIVITIES', 180, 'De Facto', '配置变更'),
('Execute_URL', 'DEVELOPER_ACTIVITIES', 60, 'De Facto', 'URL执行');

-- 插入事件类型属性定义
INSERT INTO event_type_properties (event_type_id, property_name, property_type, is_required, description) VALUES
((SELECT id FROM event_types WHERE name = 'Latency_Spike'), 'DataCenter', 'STRING', TRUE, '数据中心'),
((SELECT id FROM event_types WHERE name = 'Latency_Spike'), 'LatencyValue', 'FLOAT', TRUE, '延迟值(ms)'),
((SELECT id FROM event_types WHERE name = 'High_CPU_Usage'), 'CPUPercentage', 'FLOAT', TRUE, 'CPU使用率百分比'),
((SELECT id FROM event_types WHERE name = 'Code_Deployment'), 'DeploymentId', 'STRING', TRUE, '部署ID'),
((SELECT id FROM event_types WHERE name = 'Code_Deployment'), 'Developer', 'STRING', TRUE, '开发者'),
((SELECT id FROM event_types WHERE name = 'Configuration_Change'), 'ConfigKey', 'STRING', TRUE, '配置键'),
((SELECT id FROM event_types WHERE name = 'Configuration_Change'), 'OldValue', 'STRING', FALSE, '旧值'),
((SELECT id FROM event_types WHERE name = 'Configuration_Change'), 'NewValue', 'STRING', FALSE, '新值');