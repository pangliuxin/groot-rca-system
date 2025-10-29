#!/bin/bash

# Groot系统API功能测试脚本
# 快速测试系统的核心API功能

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

# 配置
BASE_URL="http://localhost:8080/groot"
TIMEOUT=10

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
}

log_fail() {
    echo -e "${RED}[FAIL]${NC} $1"
}

# JSON格式化函数
format_json() {
    if command -v python3 &> /dev/null; then
        python3 -m json.tool 2>/dev/null || cat
    elif command -v jq &> /dev/null; then
        jq . 2>/dev/null || cat
    else
        cat
    fi
}

# API测试函数
test_api() {
    local test_name="$1"
    local method="$2"
    local endpoint="$3"
    local data="$4"
    local expected_status="$5"
    
    log_test "$test_name"
    
    if [ -n "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X "$method" \
            -H "Content-Type: application/json" \
            -d "$data" \
            --connect-timeout $TIMEOUT \
            "$BASE_URL$endpoint" 2>/dev/null)
    else
        response=$(curl -s -w "\n%{http_code}" -X "$method" \
            --connect-timeout $TIMEOUT \
            "$BASE_URL$endpoint" 2>/dev/null)
    fi
    
    if [ $? -ne 0 ]; then
        log_fail "$test_name - 连接失败"
        return 1
    fi
    
    # 分离响应体和状态码
    body=$(echo "$response" | sed '$d')
    status_code=$(echo "$response" | tail -n1)
    
    if [ "$status_code" = "$expected_status" ]; then
        log_pass "$test_name - HTTP $status_code"
        if [ -n "$body" ]; then
            echo "$body" | format_json | head -20
        fi
        echo ""
        return 0
    else
        log_fail "$test_name - HTTP $status_code (期望: $expected_status)"
        if [ -n "$body" ]; then
            echo "响应: $body" | head -5
        fi
        echo ""
        return 1
    fi
}

# 检查应用是否运行
check_application() {
    log_info "检查应用状态..."
    
    if ! curl -f "$BASE_URL/api/rca/health" > /dev/null 2>&1; then
        log_error "Groot应用未运行或无法访问"
        log_info "请先启动应用: ./start.sh"
        exit 1
    fi
    
    log_info "应用运行正常"
    echo ""
}

# 基础API测试
test_basic_apis() {
    log_info "=== 基础API测试 ==="
    
    # 健康检查
    test_api "健康检查" "GET" "/api/rca/health" "" "200"
    
    # 系统信息
    test_api "系统信息" "GET" "/api/rca/info" "" "200"
    
    # 监控端点
    test_api "监控健康检查" "GET" "/actuator/health" "" "200"
}

# 根因分析API测试
test_rca_apis() {
    log_info "=== 根因分析API测试 ==="
    
    # 同步根因分析
    log_test "同步根因分析"
    rca_data='{
        "initialAlertServices": ["Checkout"],
        "createdBy": "api-test"
    }'
    
    rca_response=$(curl -s -X POST \
        -H "Content-Type: application/json" \
        -d "$rca_data" \
        --connect-timeout $TIMEOUT \
        "$BASE_URL/api/rca/analyze" 2>/dev/null)
    
    if [ $? -eq 0 ] && echo "$rca_response" | grep -q "sessionId"; then
        log_pass "同步根因分析"
        echo "$rca_response" | format_json
        
        # 提取会话ID
        session_id=$(echo "$rca_response" | grep -o '"sessionId":"[^"]*"' | cut -d'"' -f4)
        
        if [ -n "$session_id" ]; then
            echo ""
            log_info "会话ID: $session_id"
            
            # 测试结果查询
            test_api "查询分析会话" "GET" "/api/rca/session/$session_id" "" "200"
            test_api "查询分析结果" "GET" "/api/rca/results/$session_id" "" "200"
            test_api "查询Top-3结果" "GET" "/api/rca/results/$session_id/top/3" "" "200"
        fi
    else
        log_fail "同步根因分析"
        echo "响应: $rca_response"
    fi
    
    echo ""
    
    # 异步根因分析
    log_test "异步根因分析"
    async_data='{
        "initialAlertServices": ["Payment"],
        "createdBy": "api-test-async"
    }'
    
    async_response=$(curl -s -X POST \
        -H "Content-Type: application/json" \
        -d "$async_data" \
        --connect-timeout $TIMEOUT \
        "$BASE_URL/api/rca/analyze-async" 2>/dev/null)
    
    if [ $? -eq 0 ] && [ -n "$async_response" ]; then
        log_pass "异步根因分析"
        echo "$async_response" | format_json
        
        # 如果返回的是会话ID字符串，测试查询
        if echo "$async_response" | grep -q "RCA_"; then
            async_session_id=$(echo "$async_response" | tr -d '"')
            log_info "异步会话ID: $async_session_id"
            
            # 等待一下再查询
            sleep 2
            test_api "查询异步会话" "GET" "/api/rca/session/$async_session_id" "" "200"
        fi
    else
        log_fail "异步根因分析"
        echo "响应: $async_response"
    fi
    
    echo ""
}

# 多服务分析测试
test_multi_service_analysis() {
    log_info "=== 多服务分析测试 ==="
    
    multi_data='{
        "initialAlertServices": ["Checkout", "Service-A", "Payment"],
        "triggerTime": "2024-09-16T10:00:00",
        "createdBy": "multi-service-test"
    }'
    
    log_test "多服务根因分析"
    multi_response=$(curl -s -X POST \
        -H "Content-Type: application/json" \
        -d "$multi_data" \
        --connect-timeout $TIMEOUT \
        "$BASE_URL/api/rca/analyze" 2>/dev/null)
    
    if [ $? -eq 0 ] && echo "$multi_response" | grep -q "sessionId"; then
        log_pass "多服务根因分析"
        echo "$multi_response" | format_json
    else
        log_fail "多服务根因分析"
        echo "响应: $multi_response"
    fi
    
    echo ""
}

# 错误处理测试
test_error_handling() {
    log_info "=== 错误处理测试 ==="
    
    # 无效的服务名
    test_api "无效服务名处理" "POST" "/api/rca/analyze" \
        '{"initialAlertServices": ["NonExistentService"], "createdBy": "error-test"}' "400"
    
    # 空的服务列表
    test_api "空服务列表处理" "POST" "/api/rca/analyze" \
        '{"initialAlertServices": [], "createdBy": "error-test"}' "400"
    
    # 无效的会话ID
    test_api "无效会话ID处理" "GET" "/api/rca/session/INVALID_SESSION_ID" "" "404"
}

# 性能测试
test_performance() {
    log_info "=== 性能测试 ==="
    
    log_test "响应时间测试"
    
    start_time=$(date +%s%N)
    
    perf_response=$(curl -s -X POST \
        -H "Content-Type: application/json" \
        -d '{"initialAlertServices": ["Checkout"], "createdBy": "perf-test"}' \
        --connect-timeout $TIMEOUT \
        "$BASE_URL/api/rca/analyze" 2>/dev/null)
    
    end_time=$(date +%s%N)
    duration=$(( (end_time - start_time) / 1000000 )) # 转换为毫秒
    
    if [ $? -eq 0 ] && echo "$perf_response" | grep -q "sessionId"; then
        log_pass "响应时间测试 - ${duration}ms"
        
        # 从响应中提取执行时间
        exec_time=$(echo "$perf_response" | grep -o '"executionTimeMs":[0-9]*' | cut -d':' -f2)
        if [ -n "$exec_time" ]; then
            log_info "算法执行时间: ${exec_time}ms"
        fi
    else
        log_fail "响应时间测试"
    fi
    
    echo ""
}

# 显示测试总结
show_summary() {
    echo "=================================="
    echo "         API测试完成"
    echo "=================================="
    echo ""
    echo "测试覆盖:"
    echo "  ✓ 基础API功能"
    echo "  ✓ 根因分析功能"
    echo "  ✓ 多服务分析"
    echo "  ✓ 错误处理"
    echo "  ✓ 性能测试"
    echo ""
    echo "如需更详细的测试，请运行: ./demo.sh"
    echo ""
}

# 主函数
main() {
    echo "=================================="
    echo "      Groot系统API测试"
    echo "=================================="
    echo ""
    
    check_application
    test_basic_apis
    test_rca_apis
    test_multi_service_analysis
    test_error_handling
    test_performance
    show_summary
}

# 执行主函数
main "$@"