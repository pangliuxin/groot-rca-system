package com.groot.util;

import com.groot.model.*;
import com.groot.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 测试数据生成器
 * 生成模拟的微服务系统数据，包括服务、依赖关系、事件类型、事件和因果规则
 * 
 * 基于论文中的示例场景生成测试数据
 */
@Component
@Profile({"dev", "test"})
public class TestDataGenerator implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(TestDataGenerator.class);

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private ServiceDependencyRepository serviceDependencyRepository;

    @Autowired
    private EventTypeRepository eventTypeRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private CausalityRuleRepository causalityRuleRepository;

    @Autowired
    private EventPropertyRepository eventPropertyRepository;

    // 测试数据配置
    private static final String[] SERVICE_NAMES = {
        "Checkout", "Service-A", "Service-B", "Service-C", "Service-D", "Service-E",
        "Payment", "Inventory", "User", "Notification", "Analytics", "Gateway",
        "Database", "Cache", "MessageQueue", "FileStorage"
    };

    private static final String[] DATA_CENTERS = {"DC-A", "DC-B", "DC-C"};
    private static final String[] TECH_STACKS = {"Java", "Python", "Node.js", "Go", ".NET"};
    private static final String[] SERVICE_TYPES = {"API", "Database", "Cache", "Queue", "Storage"};

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (serviceRepository.count() > 0) {
            logger.info("测试数据已存在，跳过数据生成");
            return;
        }

        logger.info("开始生成测试数据...");

        try {
            // 1. 生成服务
            List<Service> services = generateServices();
            logger.info("生成服务数量: {}", services.size());

            // 2. 生成服务依赖关系
            List<ServiceDependency> dependencies = generateServiceDependencies(services);
            logger.info("生成服务依赖关系数量: {}", dependencies.size());

            // 3. 生成事件类型（如果不存在）
            List<EventType> eventTypes = generateEventTypes();
            logger.info("生成事件类型数量: {}", eventTypes.size());

            // 4. 生成因果规则
            List<CausalityRule> rules = generateCausalityRules(eventTypes);
            logger.info("生成因果规则数量: {}", rules.size());

            // 5. 生成模拟事件
            List<Event> events = generateEvents(services, eventTypes);
            logger.info("生成事件数量: {}", events.size());

            logger.info("测试数据生成完成！");

        } catch (Exception e) {
            logger.error("测试数据生成失败", e);
            throw e;
        }
    }

    /**
     * 生成服务
     */
    private List<Service> generateServices() {
        List<Service> services = new ArrayList<>();
        Random random = new Random();

        for (String serviceName : SERVICE_NAMES) {
            Service service = new Service();
            service.setServiceName(serviceName);
            service.setServiceType(SERVICE_TYPES[random.nextInt(SERVICE_TYPES.length)]);
            service.setTechStack(TECH_STACKS[random.nextInt(TECH_STACKS.length)]);
            service.setDataCenter(DATA_CENTERS[random.nextInt(DATA_CENTERS.length)]);
            service.setDescription("模拟服务: " + serviceName);

            services.add(service);
        }

        return serviceRepository.saveAll(services);
    }

    /**
     * 生成服务依赖关系
     * 基于论文中的示例依赖图
     */
    private List<ServiceDependency> generateServiceDependencies(List<Service> services) {
        List<ServiceDependency> dependencies = new ArrayList<>();
        Map<String, Service> serviceMap = new HashMap<>();
        
        for (Service service : services) {
            serviceMap.put(service.getServiceName(), service);
        }

        // 基于论文示例的依赖关系
        String[][] dependencyPairs = {
            {"Checkout", "Service-A"},
            {"Checkout", "Service-B"},
            {"Service-A", "Service-C"},
            {"Service-B", "Service-D"},
            {"Service-C", "Service-E"},
            {"Service-D", "Service-E"},
            {"Gateway", "Checkout"},
            {"Gateway", "User"},
            {"Gateway", "Payment"},
            {"Checkout", "Payment"},
            {"Checkout", "Inventory"},
            {"Payment", "Database"},
            {"Inventory", "Database"},
            {"User", "Database"},
            {"Analytics", "Database"},
            {"Notification", "MessageQueue"},
            {"FileStorage", "Database"}
        };

        for (String[] pair : dependencyPairs) {
            Service source = serviceMap.get(pair[0]);
            Service target = serviceMap.get(pair[1]);
            
            if (source != null && target != null) {
                ServiceDependency dependency = new ServiceDependency();
                dependency.setSourceService(source);
                dependency.setTargetService(target);
                dependency.setDependencyType("SERVICE_CALL");
                dependency.setWeight(BigDecimal.valueOf(0.5 + Math.random() * 0.5)); // 0.5-1.0
                
                dependencies.add(dependency);
            }
        }

        // 添加一些随机依赖关系
        Random random = new Random();
        for (int i = 0; i < 10; i++) {
            Service source = services.get(random.nextInt(services.size()));
            Service target = services.get(random.nextInt(services.size()));
            
            if (!source.equals(target) && !dependencyExists(dependencies, source, target)) {
                ServiceDependency dependency = new ServiceDependency();
                dependency.setSourceService(source);
                dependency.setTargetService(target);
                dependency.setDependencyType("SERVICE_CALL");
                dependency.setWeight(BigDecimal.valueOf(0.3 + Math.random() * 0.4)); // 0.3-0.7
                
                dependencies.add(dependency);
            }
        }

        return serviceDependencyRepository.saveAll(dependencies);
    }

    /**
     * 检查依赖关系是否已存在
     */
    private boolean dependencyExists(List<ServiceDependency> dependencies, Service source, Service target) {
        return dependencies.stream()
                .anyMatch(dep -> dep.getSourceService().equals(source) && dep.getTargetService().equals(target));
    }

    /**
     * 生成事件类型
     */
    private List<EventType> generateEventTypes() {
        List<EventType> eventTypes = new ArrayList<>();

        // 性能指标事件
        eventTypes.add(createEventType("High_CPU_Usage", EventType.EventCategory.PERFORMANCE_METRICS, 30, "Rule-based", "CPU使用率异常"));
        eventTypes.add(createEventType("Latency_Spike", EventType.EventCategory.PERFORMANCE_METRICS, 60, "Statistical Model", "延迟峰值"));
        eventTypes.add(createEventType("TPS_Spike", EventType.EventCategory.PERFORMANCE_METRICS, 60, "Statistical Model", "TPS峰值"));
        eventTypes.add(createEventType("High_GC_Overhead", EventType.EventCategory.PERFORMANCE_METRICS, 30, "Rule-based", "GC开销过高"));
        eventTypes.add(createEventType("Database_Anomaly", EventType.EventCategory.PERFORMANCE_METRICS, 120, "ML Model", "数据库异常"));
        eventTypes.add(createEventType("Memory_Leak", EventType.EventCategory.PERFORMANCE_METRICS, 180, "Statistical Model", "内存泄漏"));

        // 状态日志事件
        eventTypes.add(createEventType("WebAPI_Error", EventType.EventCategory.STATUS_LOGS, 30, "Statistical Model", "Web API错误"));
        eventTypes.add(createEventType("Internal_Error", EventType.EventCategory.STATUS_LOGS, 30, "Statistical Model", "内部错误"));
        eventTypes.add(createEventType("ServiceClient_Error", EventType.EventCategory.STATUS_LOGS, 30, "Statistical Model", "服务客户端错误"));
        eventTypes.add(createEventType("Bad_Host", EventType.EventCategory.STATUS_LOGS, 60, "ML Model", "主机异常"));
        eventTypes.add(createEventType("Connection_Timeout", EventType.EventCategory.STATUS_LOGS, 15, "Rule-based", "连接超时"));

        // 开发者活动事件
        eventTypes.add(createEventType("Code_Deployment", EventType.EventCategory.DEVELOPER_ACTIVITIES, 180, "De Facto", "代码部署"));
        eventTypes.add(createEventType("Configuration_Change", EventType.EventCategory.DEVELOPER_ACTIVITIES, 180, "De Facto", "配置变更"));
        eventTypes.add(createEventType("Execute_URL", EventType.EventCategory.DEVELOPER_ACTIVITIES, 60, "De Facto", "URL执行"));
        eventTypes.add(createEventType("Database_Migration", EventType.EventCategory.DEVELOPER_ACTIVITIES, 360, "De Facto", "数据库迁移"));

        return eventTypeRepository.saveAll(eventTypes);
    }

    /**
     * 创建事件类型
     */
    private EventType createEventType(String name, EventType.EventCategory category, int lookbackMinutes, String detectionTechnique, String description) {
        EventType eventType = new EventType();
        eventType.setName(name);
        eventType.setCategory(category);
        eventType.setLookbackPeriodMinutes(lookbackMinutes);
        eventType.setDetectionTechnique(detectionTechnique);
        eventType.setDescription(description);
        eventType.setIsActive(true);
        return eventType;
    }

    /**
     * 生成因果规则
     */
    private List<CausalityRule> generateCausalityRules(List<EventType> eventTypes) {
        List<CausalityRule> rules = new ArrayList<>();
        Map<String, EventType> eventTypeMap = new HashMap<>();
        
        for (EventType eventType : eventTypes) {
            eventTypeMap.put(eventType.getName(), eventType);
        }

        // 基于论文示例的因果规则
        rules.add(createRule("CodeDeployment_to_LatencySpike", 
                           eventTypeMap.get("Code_Deployment"), eventTypeMap.get("Latency_Spike"),
                           CausalityRule.Direction.CAUSES, CausalityRule.TargetService.SELF, null));

        rules.add(createRule("LatencySpike_to_APITimeout", 
                           eventTypeMap.get("Latency_Spike"), eventTypeMap.get("WebAPI_Error"),
                           CausalityRule.Direction.CAUSES, CausalityRule.TargetService.DOWNSTREAM, null));

        rules.add(createRule("HighCPU_to_LatencySpike", 
                           eventTypeMap.get("High_CPU_Usage"), eventTypeMap.get("Latency_Spike"),
                           CausalityRule.Direction.CAUSES, CausalityRule.TargetService.SELF, null));

        rules.add(createRule("DatabaseAnomaly_to_LatencySpike", 
                           eventTypeMap.get("Database_Anomaly"), eventTypeMap.get("Latency_Spike"),
                           CausalityRule.Direction.CAUSES, CausalityRule.TargetService.UPSTREAM, null));

        // 条件规则：同一数据中心的延迟峰值传播
        rules.add(createRule("LatencySpike_SameDataCenter", 
                           eventTypeMap.get("Latency_Spike"), eventTypeMap.get("Latency_Spike"),
                           CausalityRule.Direction.CAUSES, CausalityRule.TargetService.UPSTREAM, 
                           "source.DataCenter == target.DataCenter"));

        // 动态规则：数据库问题
        CausalityRule dynamicRule = createRule("DatabaseIssue_Dynamic", 
                                             eventTypeMap.get("Database_Anomaly"), eventTypeMap.get("Internal_Error"),
                                             CausalityRule.Direction.CAUSES, CausalityRule.TargetService.SPECIFIC, null);
        dynamicRule.setTargetType(CausalityRule.TargetType.DYNAMIC);
        dynamicRule.setSpecificServiceName("DB-1");
        rules.add(dynamicRule);

        // 更多规则
        rules.add(createRule("ConfigChange_to_Error", 
                           eventTypeMap.get("Configuration_Change"), eventTypeMap.get("Internal_Error"),
                           CausalityRule.Direction.CAUSES, CausalityRule.TargetService.SELF, null));

        rules.add(createRule("MemoryLeak_to_HighGC", 
                           eventTypeMap.get("Memory_Leak"), eventTypeMap.get("High_GC_Overhead"),
                           CausalityRule.Direction.CAUSES, CausalityRule.TargetService.SELF, null));

        rules.add(createRule("ConnectionTimeout_to_ServiceError", 
                           eventTypeMap.get("Connection_Timeout"), eventTypeMap.get("ServiceClient_Error"),
                           CausalityRule.Direction.CAUSES, CausalityRule.TargetService.DOWNSTREAM, null));

        return causalityRuleRepository.saveAll(rules);
    }

    /**
     * 创建因果规则
     */
    private CausalityRule createRule(String ruleName, EventType sourceEventType, EventType targetEventType,
                                   CausalityRule.Direction direction, CausalityRule.TargetService targetService,
                                   String conditionExpression) {
        CausalityRule rule = new CausalityRule();
        rule.setRuleName(ruleName);
        rule.setSourceEventType(sourceEventType);
        rule.setTargetEventType(targetEventType);
        rule.setDirection(direction);
        rule.setTargetService(targetService);
        rule.setConditionExpression(conditionExpression);
        rule.setWeight(BigDecimal.valueOf(0.7 + Math.random() * 0.3)); // 0.7-1.0
        rule.setIsActive(true);
        rule.setPriority((int) (Math.random() * 10));
        rule.setCreatedBy("TestDataGenerator");
        return rule;
    }

    /**
     * 生成模拟事件
     */
    private List<Event> generateEvents(List<Service> services, List<EventType> eventTypes) {
        List<Event> events = new ArrayList<>();
        Random random = new Random();
        LocalDateTime baseTime = LocalDateTime.now().minusHours(2);

        // 为每个服务生成一些事件
        for (Service service : services) {
            int eventCount = 3 + random.nextInt(8); // 每个服务3-10个事件
            
            for (int i = 0; i < eventCount; i++) {
                EventType eventType = eventTypes.get(random.nextInt(eventTypes.size()));
                
                Event event = new Event();
                event.setService(service);
                event.setEventType(eventType);
                event.setStartTime(baseTime.plusMinutes(random.nextInt(120))); // 过去2小时内
                event.setSeverity(Event.EventSeverity.values()[random.nextInt(Event.EventSeverity.values().length)]);
                event.setConfidenceScore(BigDecimal.valueOf(0.6 + Math.random() * 0.4)); // 0.6-1.0
                
                // 添加一些原始数据
                event.setRawData("{\"metric\": \"" + eventType.getName() + "\", \"value\": " + (random.nextDouble() * 100) + "}");
                
                events.add(event);
            }
        }

        events = eventRepository.saveAll(events);

        // 为事件添加属性
        generateEventProperties(events);

        return events;
    }

    /**
     * 生成事件属性
     */
    private void generateEventProperties(List<Event> events) {
        Random random = new Random();
        
        for (Event event : events) {
            List<EventProperty> properties = new ArrayList<>();
            
            // 根据事件类型添加相应属性
            String eventTypeName = event.getEventType().getName();
            
            if ("Latency_Spike".equals(eventTypeName)) {
                properties.add(new EventProperty(event, "DataCenter", event.getService().getDataCenter()));
                properties.add(new EventProperty(event, "LatencyValue", String.valueOf(100 + random.nextInt(900))));
            } else if ("High_CPU_Usage".equals(eventTypeName)) {
                properties.add(new EventProperty(event, "CPUPercentage", String.valueOf(70 + random.nextInt(30))));
            } else if ("Code_Deployment".equals(eventTypeName)) {
                properties.add(new EventProperty(event, "DeploymentId", "DEP-" + System.currentTimeMillis()));
                properties.add(new EventProperty(event, "Developer", "dev" + (1 + random.nextInt(5))));
            } else if ("Configuration_Change".equals(eventTypeName)) {
                properties.add(new EventProperty(event, "ConfigKey", "config.timeout"));
                properties.add(new EventProperty(event, "OldValue", "30"));
                properties.add(new EventProperty(event, "NewValue", "60"));
            }
            
            // 添加通用属性
            properties.add(new EventProperty(event, "Source", "TestDataGenerator"));
            properties.add(new EventProperty(event, "Environment", "test"));
            
            if (!properties.isEmpty()) {
                eventPropertyRepository.saveAll(properties);
            }
        }
    }

    /**
     * 生成特定的测试场景
     * 基于论文中的示例场景
     */
    public void generatePaperExampleScenario() {
        logger.info("生成论文示例场景...");
        
        // 获取相关服务
        Service checkout = serviceRepository.findByServiceName("Checkout").orElse(null);
        Service serviceA = serviceRepository.findByServiceName("Service-A").orElse(null);
        Service serviceC = serviceRepository.findByServiceName("Service-C").orElse(null);
        Service serviceE = serviceRepository.findByServiceName("Service-E").orElse(null);
        
        if (checkout == null || serviceA == null || serviceC == null || serviceE == null) {
            logger.warn("无法找到论文示例所需的服务");
            return;
        }
        
        // 获取相关事件类型
        EventType apiTimeoutType = eventTypeRepository.findByName("WebAPI_Error").orElse(null);
        EventType latencySpikeType = eventTypeRepository.findByName("Latency_Spike").orElse(null);
        EventType codeDeploymentType = eventTypeRepository.findByName("Code_Deployment").orElse(null);
        
        if (apiTimeoutType == null || latencySpikeType == null || codeDeploymentType == null) {
            logger.warn("无法找到论文示例所需的事件类型");
            return;
        }
        
        LocalDateTime incidentTime = LocalDateTime.now().minusMinutes(30);
        
        // 创建事件链：Code Deployment -> Latency Spike -> API Timeout
        
        // 1. Service-E 的代码部署事件（根因）
        Event codeDeployment = new Event(serviceE, codeDeploymentType, incidentTime.minusMinutes(25));
        codeDeployment.setSeverity(Event.EventSeverity.MEDIUM);
        codeDeployment.setConfidenceScore(BigDecimal.valueOf(0.95));
        eventRepository.save(codeDeployment);
        
        // 添加部署事件属性
        eventPropertyRepository.save(new EventProperty(codeDeployment, "DeploymentId", "DEP-20240915-001"));
        eventPropertyRepository.save(new EventProperty(codeDeployment, "Developer", "john.doe"));
        
        // 2. Service-E 的延迟峰值事件
        Event latencySpikeE = new Event(serviceE, latencySpikeType, incidentTime.minusMinutes(20));
        latencySpikeE.setSeverity(Event.EventSeverity.HIGH);
        latencySpikeE.setConfidenceScore(BigDecimal.valueOf(0.90));
        eventRepository.save(latencySpikeE);
        
        eventPropertyRepository.save(new EventProperty(latencySpikeE, "DataCenter", serviceE.getDataCenter()));
        eventPropertyRepository.save(new EventProperty(latencySpikeE, "LatencyValue", "850"));
        
        // 3. Service-C 的延迟峰值事件（同数据中心传播）
        Event latencySpikeC = new Event(serviceC, latencySpikeType, incidentTime.minusMinutes(15));
        latencySpikeC.setSeverity(Event.EventSeverity.HIGH);
        latencySpikeC.setConfidenceScore(BigDecimal.valueOf(0.85));
        eventRepository.save(latencySpikeC);
        
        eventPropertyRepository.save(new EventProperty(latencySpikeC, "DataCenter", serviceE.getDataCenter())); // 同数据中心
        eventPropertyRepository.save(new EventProperty(latencySpikeC, "LatencyValue", "650"));
        
        // 4. Service-A 的API超时事件
        Event apiTimeoutA = new Event(serviceA, apiTimeoutType, incidentTime.minusMinutes(10));
        apiTimeoutA.setSeverity(Event.EventSeverity.CRITICAL);
        apiTimeoutA.setConfidenceScore(BigDecimal.valueOf(0.88));
        eventRepository.save(apiTimeoutA);
        
        // 5. Checkout 的API超时事件（初始告警）
        Event apiTimeoutCheckout = new Event(checkout, apiTimeoutType, incidentTime.minusMinutes(5));
        apiTimeoutCheckout.setSeverity(Event.EventSeverity.CRITICAL);
        apiTimeoutCheckout.setConfidenceScore(BigDecimal.valueOf(0.92));
        eventRepository.save(apiTimeoutCheckout);
        
        logger.info("论文示例场景生成完成");
    }
}