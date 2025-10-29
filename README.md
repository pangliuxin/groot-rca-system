# Groot RCA System

基于论文实现的微服务根因分析系统，使用GrootRank算法进行智能故障诊断。

## 项目概述

Groot RCA System是一个基于Spring Boot的微服务根因分析系统，实现了以下核心功能：

- **智能根因分析**：基于GrootRank算法的故障根因定位
- **事件图构建**：自动构建服务依赖关系图
- **实时监控**：支持实时事件处理和分析
- **性能优化**：包含缓存机制和性能监控
- **RESTful API**：提供完整的API接口

### 核心特性

- **事件图构建**: 基于监控事件构建因果关系图，而非传统的服务级别图
- **GrootRank算法**: 定制化的PageRank算法，针对根因分析优化
- **规则引擎**: 支持静态规则、动态规则和条件规则
- **多数据源支持**: 整合性能指标、状态日志和开发者活动
- **实时分析**: 支持实时和异步根因分析
- **可扩展架构**: 支持大规模微服务环境（5000+服务）

## 技术架构

### 系统组件

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   控制器层      │    │    服务层       │    │   算法层        │
│ RCA Controller  │ -> │ RCA Service     │ -> │ GrootRank      │
│                 │    │ Event Service   │    │ EventGraphBuilder│
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         v                       v                       v
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   数据访问层    │    │    模型层       │    │   工具层        │
│ JPA Repository  │    │ Entity Models   │    │ TestDataGen    │
│                 │    │ Event, Service  │    │ Utilities      │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### 核心算法流程

1. **服务依赖图构建**: 基于初始告警服务，构建半径为r的依赖子图
2. **事件收集**: 从相关服务收集指定时间范围内的事件
3. **因果链接构建**: 应用规则引擎建立事件间的因果关系
4. **GrootRank计算**: 使用定制化PageRank算法计算根因分数
5. **结果排序**: 结合访问距离和历史频率进行最终排序

## 快速开始

### 环境要求

- Java 11+
- Maven 3.6+
- MySQL 8.0+ (生产环境) 或 H2 (开发环境)

### 安装步骤

1. **克隆项目**
```bash
git clone <repository-url>
cd groot-rca-system
```

2. **编译项目**
```bash
mvn clean compile
```

3. **运行测试**
```bash
mvn test
```

4. **启动应用**
```bash
# 开发环境 (使用H2内存数据库)
mvn spring-boot:run

# 或者使用生产配置
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

5. **访问应用**
- 应用地址: http://localhost:8080/groot
- H2控制台: http://localhost:8080/groot/h2-console
- 健康检查: http://localhost:8080/groot/api/rca/health

### 数据库配置

#### 开发环境 (H2)
应用默认使用H2内存数据库，无需额外配置。

#### 生产环境 (MySQL)
1. 创建数据库:
```sql
CREATE DATABASE groot_rca CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'groot_user'@'localhost' IDENTIFIED BY 'groot_password';
GRANT ALL PRIVILEGES ON groot_rca.* TO 'groot_user'@'localhost';
```

2. 导入数据库结构:
```bash
mysql -u groot_user -p groot_rca < database_schema.sql
```

3. 使用生产配置启动:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## API使用指南

### 执行根因分析

```bash
# 同步分析
curl -X POST http://localhost:8080/groot/api/rca/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "initialAlertServices": ["Checkout", "Service-A"],
    "triggerTime": "2024-09-15T10:30:00",
    "createdBy": "admin"
  }'

# 异步分析
curl -X POST http://localhost:8080/groot/api/rca/analyze-async \
  -H "Content-Type: application/json" \
  -d '{
    "initialAlertServices": ["Checkout"],
    "triggerTime": "2024-09-15T10:30:00"
  }'
```

### 查询分析结果

```bash
# 获取会话信息
curl http://localhost:8080/groot/api/rca/session/{sessionId}

# 获取所有结果
curl http://localhost:8086/groot/api/rca/results/RCA-1758018445537-bf7a9785

# 获取Top-K结果
curl http://localhost:8080/groot/api/rca/results/{sessionId}/top/5
```

## 测试数据

系统在开发环境下会自动生成测试数据，包括：

- **16个模拟服务**: Checkout, Service-A~E, Payment, Inventory等
- **15种事件类型**: 涵盖性能指标、状态日志和开发者活动
- **服务依赖关系**: 基于论文示例的依赖图
- **因果规则**: 包括静态规则、动态规则和条件规则
- **模拟事件**: 每个服务3-10个随机事件

### 论文示例场景

系统包含基于论文图1的完整示例场景：
1. Service-E发生代码部署
2. 导致Service-E延迟峰值
3. 传播到Service-C (同数据中心)
4. 影响Service-A API调用
5. 最终导致Checkout服务超时

可以通过以下API触发此场景的分析：
```bash
curl -X POST http://localhost:8080/groot/api/rca/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "initialAlertServices": ["Checkout"],
    "createdBy": "demo"
  }'
```

## 配置说明

### 核心配置参数

```yaml
groot:
  # 服务依赖图配置
  dependency-graph:
    radius: 2                    # 依赖图构建半径
    max-services: 1000          # 最大服务数量
    update-interval-hours: 24   # 依赖图更新间隔
  
  # PageRank算法配置
  pagerank:
    alpha: 0.85                 # 阻尼系数
    max-iterations: 100         # 最大迭代次数
    convergence-threshold: 0.0001 # 收敛阈值
    dangling-node-factor: 0.5   # 悬空节点因子
  
  # 事件处理配置
  event:
    default-lookback-minutes: 60  # 默认回溯时间
    max-lookback-minutes: 1440   # 最大回溯时间
    batch-size: 1000            # 批处理大小
    min-confidence-threshold: 0.6 # 最小置信度阈值
  
  # 根因分析配置
  rca:
    max-execution-time-seconds: 30 # 最大执行时间
    top-k-results: 10             # 返回结果数量
    enable-historical-frequency: true  # 启用历史频率
    enable-access-distance: true      # 启用访问距离
```

## 项目结构

```
groot-rca-system/
├── src/main/java/com/groot/
│   ├── algorithm/              # 核心算法实现
│   │   ├── GrootRankAlgorithm.java
│   │   └── EventGraphBuilder.java
│   ├── controller/             # REST API控制器
│   │   └── RootCauseAnalysisController.java
│   ├── model/                  # 数据模型
│   │   ├── Service.java
│   │   ├── Event.java
│   │   ├── EventType.java
│   │   ├── CausalityRule.java
│   │   └── ...
│   ├── repository/             # 数据访问层
│   │   ├── ServiceRepository.java
│   │   ├── EventRepository.java
│   │   └── ...
│   ├── service/                # 业务逻辑层
│   │   ├── RootCauseAnalysisService.java
│   │   ├── EventService.java
│   │   └── ...
│   └── util/                   # 工具类
│       └── TestDataGenerator.java
├── src/main/resources/
│   ├── application.yml         # 应用配置
│   └── logback-spring.xml      # 日志配置
└── src/test/java/              # 测试代码
```

## 性能指标

基于论文评估结果，系统具备以下性能特征：

- **准确率**: Top-1准确率78%，Top-3准确率95%
- **执行时间**: 平均1秒，最大5秒以内
- **可扩展性**: 支持5000+服务规模
- **并发处理**: 支持多会话并行分析

## 扩展开发

### 添加新的事件类型

1. 在数据库中插入新的事件类型:
```sql
INSERT INTO event_types (name, category, lookback_period_minutes, detection_technique, description) 
VALUES ('Custom_Event', 'PERFORMANCE_METRICS', 60, 'Custom Detection', '自定义事件类型');
```

2. 添加事件类型属性定义:
```sql
INSERT INTO event_type_properties (event_type_id, property_name, property_type, is_required, description) 
VALUES ((SELECT id FROM event_types WHERE name = 'Custom_Event'), 'CustomProperty', 'STRING', true, '自定义属性');
```

### 添加新的因果规则

```sql
INSERT INTO causality_rules (rule_name, source_event_type_id, target_event_type_id, direction, target_service, weight, is_active, created_by) 
VALUES ('Custom_Rule', 
        (SELECT id FROM event_types WHERE name = 'Source_Event'), 
        (SELECT id FROM event_types WHERE name = 'Target_Event'), 
        'CAUSES', 'DOWNSTREAM', 0.8, true, 'admin');
```

### 自定义检测算法

实现`EventDetector`接口来添加自定义的事件检测逻辑:

```java
@Component
public class CustomEventDetector implements EventDetector {
    @Override
    public List<Event> detectEvents(Service service, LocalDateTime startTime, LocalDateTime endTime) {
        // 自定义检测逻辑
        return detectedEvents;
    }
}
```

## 监控和运维

### 健康检查

```bash
# 应用健康状态
curl http://localhost:8080/groot/actuator/health

# 详细指标
curl http://localhost:8080/groot/actuator/metrics
```

### 日志配置

日志文件位置: `logs/groot-rca-system.log`

调整日志级别:
```yaml
logging:
  level:
    com.groot: DEBUG
    org.springframework: INFO
```

## 故障排除

### 常见问题

1. **内存不足**
   - 增加JVM堆内存: `-Xmx2g`
   - 调整事件批处理大小: `groot.event.batch-size`

2. **数据库连接问题**
   - 检查数据库连接配置
   - 验证用户权限
   - 确认数据库服务状态

3. **分析超时**
   - 增加最大执行时间: `groot.rca.max-execution-time-seconds`
   - 减少依赖图半径: `groot.dependency-graph.radius`

4. **规则冲突**
   - 检查规则优先级设置
   - 验证条件表达式语法
   - 查看系统日志获取详细错误信息

### 调试模式

启用调试模式获取详细日志:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--logging.level.com.groot=DEBUG"
```

## GitHub部署指南

### 创建GitHub仓库并推送代码

1. **在GitHub上创建新仓库**
   - 访问 https://github.com/new
   - 仓库名称: `groot-rca-system`
   - 描述: `基于论文实现的Groot根因分析系统 - 一个完整的Java Spring Boot微服务架构项目`
   - 选择公开或私有
   - 不要初始化README（因为本地已有）

2. **初始化本地Git仓库并推送**
```bash
# 在项目根目录执行
cd groot-rca-system

# 初始化Git仓库
git init

# 添加所有文件
git add .

# 提交初始版本
git commit -m "Initial commit: Groot RCA System with optimized repository methods"

# 添加远程仓库（替换为你的GitHub用户名）
git remote add origin https://github.com/YOUR_USERNAME/groot-rca-system.git

# 推送到GitHub
git branch -M main
git push -u origin main
```

3. **验证部署**
```bash
# 克隆仓库到新目录进行验证
git clone https://github.com/YOUR_USERNAME/groot-rca-system.git test-deployment
cd test-deployment

# 编译和测试
mvn clean compile
mvn test
mvn spring-boot:run
```

### 持续集成配置

项目包含以下自动化脚本：
- `quick-deploy.sh`: 快速部署脚本
- `deploy-verify.sh`: 部署验证脚本
- `api-test.sh`: API测试脚本
- `demo.sh`: 演示脚本

### 项目结构说明

```
groot-rca-system/
├── src/main/java/com/groot/          # 主要源代码
│   ├── algorithm/                    # GrootRank算法实现
│   ├── controller/                   # REST API控制器
│   ├── model/                        # 数据模型
│   ├── repository/                   # 数据访问层
│   ├── service/                      # 业务逻辑层
│   └── util/                         # 工具类
├── src/main/resources/               # 配置文件
├── src/test/java/                    # 测试代码
├── config/                           # 外部配置文件
├── data/                             # 测试数据
├── logs/                             # 日志文件
├── database.sql                      # 数据库初始化脚本
└── README.md                         # 项目文档
```

## 贡献指南

1. Fork项目
2. 创建特性分支: `git checkout -b feature/new-feature`
3. 提交更改: `git commit -am 'Add new feature'`
4. 推送分支: `git push origin feature/new-feature`
5. 创建Pull Request

## 许可证

本项目基于MIT许可证开源。详见LICENSE文件。

## 参考文献

Wang, H., Wu, Z., Jiang, H., Huang, Y., Wang, J., Kopru, S., & Xie, T. (2021). Groot: An Event-graph-based Approach for Root Cause Analysis in Industrial Settings. arXiv preprint arXiv:2108.00344.

## 联系方式

如有问题或建议，请通过以下方式联系：

- 项目Issues: [GitHub Issues](https://github.com/your-repo/groot-rca-system/issues)
- 邮箱: your-email@example.com

---

**注意**: 本项目为学术研究和教育目的实现，在生产环境使用前请进行充分测试和验证。