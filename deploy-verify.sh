#!/bin/bash

# Groot系统部署验证脚本
# 自动化验证部署过程的每个步骤

# 设置脚本执行目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# 验证结果统计
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

log_test() {
    echo -e "${CYAN}[TEST]${NC} $1"
}

log_pass() {
    echo -e "${GREEN}[PASS]${NC} $1"
    ((PASSED_TESTS++))
}

log_fail() {
    echo -e "${RED}[FAIL]${NC} $1"
    ((FAILED_TESTS++))
}

# 测试函数
run_test() {
    local test_name="$1"
    local test_command="$2"
    
    ((TOTAL_TESTS++))
    log_test "执行测试: $test_name"
    
    if eval "$test_command" > /dev/null 2>&1; then
        log_pass "$test_name"
        return 0
    else
        log_fail "$test_name"
        return 1
    fi
}

# 等待函数
wait_for_condition() {
    local condition="$1"
    local timeout="$2"
    local message="$3"
    
    log_info "$message"
    
    for ((i=1; i<=timeout; i++)); do
        if eval "$condition" > /dev/null 2>&1; then
            log_pass "条件满足: $message"
            return 0
        fi
        echo -n "."
        sleep 1
    done
    
    echo ""
    log_fail "超时: $message"
    return 1
}

# 显示测试报告
show_test_report() {
    echo ""
    echo "=================================="
    echo "         部署验证报告"
    echo "=================================="
    echo "总测试数: $TOTAL_TESTS"
    echo "通过测试: $PASSED_TESTS"
    echo "失败测试: $FAILED_TESTS"
    
    if [ $FAILED_TESTS -eq 0 ]; then
        log_pass "所有测试通过！部署验证成功！"
        return 0
    else
        log_fail "有 $FAILED_TESTS 个测试失败，请检查部署配置"
        return 1
    fi
}

# 1. 环境检查
check_environment() {
    log_info "=== 步骤1: 环境检查 ==="
    
    # 检查Java
    run_test "Java安装检查" "command -v java"
    
    if command -v java > /dev/null 2>&1; then
        JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | awk -F '.' '{print $1}')
        if [ "$JAVA_VERSION" -ge 11 ]; then
            log_pass "Java版本检查 (版本: $JAVA_VERSION)"
            ((PASSED_TESTS++))
        else
            log_fail "Java版本过低 (版本: $JAVA_VERSION, 需要: 11+)"
            ((FAILED_TESTS++))
        fi
        ((TOTAL_TESTS++))
    fi
    
    # 检查Maven
    run_test "Maven安装检查" "command -v mvn"
    
    # 检查JAVA_HOME
    if [ -n "$JAVA_HOME" ]; then
        run_test "JAVA_HOME设置检查" "test -d '$JAVA_HOME'"
    else
        log_warn "JAVA_HOME未设置，尝试自动设置"
        export JAVA_HOME=$(dirname $(dirname $(readlink -f $(which java))))
        if [ -d "$JAVA_HOME" ]; then
            log_info "自动设置JAVA_HOME: $JAVA_HOME"
        fi
    fi
    
    # 检查端口占用
    run_test "端口8080可用性检查" "! netstat -tuln 2>/dev/null | grep -q ':8080 '"
    
    echo ""
}

# 2. 项目结构检查
check_project_structure() {
    log_info "=== 步骤2: 项目结构检查 ==="
    
    # 检查关键文件
    run_test "pom.xml存在检查" "test -f pom.xml"
    run_test "启动脚本存在检查" "test -f start.sh"
    run_test "演示脚本存在检查" "test -f demo.sh"
    run_test "应用配置文件检查" "test -f src/main/resources/application.yml"
    run_test "主类文件检查" "test -f src/main/java/com/groot/GrootRcaApplication.java"
    
    # 检查目录结构
    run_test "源码目录结构检查" "test -d src/main/java/com/groot"
    run_test "资源目录结构检查" "test -d src/main/resources"
    run_test "测试目录结构检查" "test -d src/test"
    
    # 检查脚本权限
    if [ -f start.sh ]; then
        if [ ! -x start.sh ]; then
            log_info "设置start.sh执行权限"
            chmod +x start.sh
        fi
        run_test "启动脚本权限检查" "test -x start.sh"
    fi
    
    if [ -f demo.sh ]; then
        if [ ! -x demo.sh ]; then
            log_info "设置demo.sh执行权限"
            chmod +x demo.sh
        fi
        run_test "演示脚本权限检查" "test -x demo.sh"
    fi
    
    echo ""
}

# 3. 依赖和构建检查
check_build() {
    log_info "=== 步骤3: 依赖和构建检查 ==="
    
    # 检查Maven配置
    run_test "Maven配置验证" "mvn help:effective-pom -q"
    
    # 下载依赖
    log_info "下载Maven依赖..."
    if mvn dependency:resolve -q; then
        log_pass "Maven依赖下载"
        ((PASSED_TESTS++))
    else
        log_fail "Maven依赖下载"
        ((FAILED_TESTS++))
    fi
    ((TOTAL_TESTS++))
    
    # 编译项目
    log_info "编译项目..."
    if mvn clean compile -q; then
        log_pass "项目编译"
        ((PASSED_TESTS++))
    else
        log_fail "项目编译"
        ((FAILED_TESTS++))
    fi
    ((TOTAL_TESTS++))
    
    # 运行测试
    log_info "运行单元测试..."
    if mvn test -q; then
        log_pass "单元测试"
        ((PASSED_TESTS++))
    else
        log_warn "单元测试失败，但继续验证"
        ((FAILED_TESTS++))
    fi
    ((TOTAL_TESTS++))
    
    # 打包应用
    log_info "打包应用..."
    if mvn package -DskipTests -q; then
        log_pass "应用打包"
        ((PASSED_TESTS++))
        run_test "JAR文件生成检查" "test -f target/groot-rca-system-1.0.0.jar"
    else
        log_fail "应用打包"
        ((FAILED_TESTS++))
    fi
    ((TOTAL_TESTS++))
    
    echo ""
}

# 4. 应用启动检查
check_application_startup() {
    log_info "=== 步骤4: 应用启动检查 ==="
    
    # 停止可能运行的应用
    log_info "停止可能运行的应用实例..."
    pkill -f "groot-rca-system" 2>/dev/null || true
    sleep 2
    
    # 启动应用
    log_info "启动应用..."
    if [ -f target/groot-rca-system-1.0.0.jar ]; then
        # 后台启动应用
        nohup java -jar target/groot-rca-system-1.0.0.jar > logs/startup-verify.log 2>&1 &
        APP_PID=$!
        echo $APP_PID > groot-verify.pid
        
        # 等待应用启动
        if wait_for_condition "curl -f http://localhost:8080/groot/api/rca/health" 60 "等待应用启动"; then
            log_pass "应用启动成功"
            ((PASSED_TESTS++))
        else
            log_fail "应用启动超时"
            ((FAILED_TESTS++))
            # 显示启动日志
            if [ -f logs/startup-verify.log ]; then
                log_error "启动日志:"
                tail -20 logs/startup-verify.log
            fi
        fi
        ((TOTAL_TESTS++))
    else
        log_fail "JAR文件不存在，跳过启动测试"
        ((FAILED_TESTS++))
        ((TOTAL_TESTS++))
        return 1
    fi
    
    echo ""
}

# 5. API功能检查
check_api_functionality() {
    log_info "=== 步骤5: API功能检查 ==="
    
    # 检查健康检查端点
    run_test "健康检查API" "curl -f http://localhost:8080/groot/api/rca/health"
    
    # 检查系统信息API
    run_test "系统信息API" "curl -f http://localhost:8080/groot/api/rca/info"
    
    # 检查监控端点
    run_test "监控健康端点" "curl -f http://localhost:8080/groot/actuator/health"
    
    # 测试根因分析API
    log_info "测试根因分析API..."
    ANALYSIS_RESPONSE=$(curl -s -X POST http://localhost:8080/groot/api/rca/analyze \
        -H "Content-Type: application/json" \
        -d '{
            "initialAlertServices": ["Checkout"],
            "createdBy": "verification-test"
        }' 2>/dev/null)
    
    if [ $? -eq 0 ] && echo "$ANALYSIS_RESPONSE" | grep -q "sessionId"; then
        log_pass "根因分析API"
        ((PASSED_TESTS++))
        
        # 提取会话ID并测试结果查询
        SESSION_ID=$(echo "$ANALYSIS_RESPONSE" | grep -o '"sessionId":"[^"]*"' | cut -d'"' -f4)
        if [ -n "$SESSION_ID" ]; then
            run_test "分析结果查询API" "curl -f http://localhost:8080/groot/api/rca/results/$SESSION_ID/top/3"
        fi
    else
        log_fail "根因分析API"
        ((FAILED_TESTS++))
    fi
    ((TOTAL_TESTS++))
    
    echo ""
}

# 6. 数据库检查
check_database() {
    log_info "=== 步骤6: 数据库检查 ==="
    
    # 检查H2控制台（开发环境）
    run_test "H2控制台访问" "curl -f http://localhost:8080/groot/h2-console"
    
    # 检查数据库连接状态
    DB_STATUS=$(curl -s http://localhost:8080/groot/actuator/health 2>/dev/null | grep -o '"db":{"status":"[^"]*"' | cut -d'"' -f6)
    if [ "$DB_STATUS" = "UP" ]; then
        log_pass "数据库连接状态"
        ((PASSED_TESTS++))
    else
        log_fail "数据库连接状态 (状态: $DB_STATUS)"
        ((FAILED_TESTS++))
    fi
    ((TOTAL_TESTS++))
    
    # 检查测试数据
    SYSTEM_INFO=$(curl -s http://localhost:8080/groot/api/rca/info 2>/dev/null)
    if echo "$SYSTEM_INFO" | grep -q "servicesCount"; then
        log_pass "测试数据加载"
        ((PASSED_TESTS++))
        
        # 显示数据统计
        SERVICES_COUNT=$(echo "$SYSTEM_INFO" | grep -o '"servicesCount":[0-9]*' | cut -d':' -f2)
        EVENTS_COUNT=$(echo "$SYSTEM_INFO" | grep -o '"testEventsCount":[0-9]*' | cut -d':' -f2)
        log_info "数据统计: 服务数=$SERVICES_COUNT, 事件数=$EVENTS_COUNT"
    else
        log_fail "测试数据加载"
        ((FAILED_TESTS++))
    fi
    ((TOTAL_TESTS++))
    
    echo ""
}

# 7. 性能和资源检查
check_performance() {
    log_info "=== 步骤7: 性能和资源检查 ==="
    
    if [ -f groot-verify.pid ]; then
        APP_PID=$(cat groot-verify.pid)
        
        # 检查进程状态
        if kill -0 $APP_PID 2>/dev/null; then
            log_pass "应用进程运行状态"
            ((PASSED_TESTS++))
            
            # 检查内存使用
            MEMORY_USAGE=$(ps -p $APP_PID -o pid,vsz,rss,pmem --no-headers 2>/dev/null)
            if [ -n "$MEMORY_USAGE" ]; then
                log_pass "内存使用检查"
                log_info "内存使用: $MEMORY_USAGE"
                ((PASSED_TESTS++))
            else
                log_fail "内存使用检查"
                ((FAILED_TESTS++))
            fi
            ((TOTAL_TESTS++))
        else
            log_fail "应用进程运行状态"
            ((FAILED_TESTS++))
        fi
        ((TOTAL_TESTS++))
    fi
    
    # 检查JVM指标
    JVM_MEMORY=$(curl -s http://localhost:8080/groot/actuator/metrics/jvm.memory.used 2>/dev/null)
    if echo "$JVM_MEMORY" | grep -q "measurements"; then
        log_pass "JVM内存指标"
        ((PASSED_TESTS++))
    else
        log_fail "JVM内存指标"
        ((FAILED_TESTS++))
    fi
    ((TOTAL_TESTS++))
    
    echo ""
}

# 8. 清理
cleanup() {
    log_info "=== 步骤8: 清理 ==="
    
    if [ -f groot-verify.pid ]; then
        APP_PID=$(cat groot-verify.pid)
        if kill -0 $APP_PID 2>/dev/null; then
            log_info "停止验证应用实例 (PID: $APP_PID)"
            kill -TERM $APP_PID
            
            # 等待进程停止
            for i in {1..10}; do
                if ! kill -0 $APP_PID 2>/dev/null; then
                    break
                fi
                sleep 1
            done
            
            # 强制停止
            if kill -0 $APP_PID 2>/dev/null; then
                kill -KILL $APP_PID
            fi
        fi
        rm -f groot-verify.pid
    fi
    
    # 清理日志文件
    if [ -f logs/startup-verify.log ]; then
        mv logs/startup-verify.log logs/startup-verify-$(date +%Y%m%d_%H%M%S).log
    fi
    
    log_info "清理完成"
}

# 主函数
main() {
    echo "=================================="
    echo "    Groot系统部署验证脚本"
    echo "=================================="
    echo ""
    
    # 创建日志目录
    mkdir -p logs
    
    # 执行验证步骤
    check_environment
    check_project_structure
    check_build
    check_application_startup
    check_api_functionality
    check_database
    check_performance
    
    # 显示测试报告
    show_test_report
    TEST_RESULT=$?
    
    # 清理
    cleanup
    
    # 返回测试结果
    exit $TEST_RESULT
}

# 信号处理
trap cleanup EXIT INT TERM

# 执行主函数
main "$@"