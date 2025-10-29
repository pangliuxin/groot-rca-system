#!/bin/bash

# Groot根因分析系统演示脚本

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

log_demo() {
    echo -e "${CYAN}[DEMO]${NC} $1"
}

# 等待用户输入
wait_for_user() {
    echo -e "${YELLOW}按回车键继续...${NC}"
    read -r
}

# 检查应用是否运行
check_application() {
    if ! curl -s http://localhost:8080/groot/api/rca/health > /dev/null 2>&1; then
        log_error "Groot应用未运行，请先启动应用"
        log_info "运行命令: ./start.sh"
        exit 1
    fi
    log_info "Groot应用运行正常"
}

# 显示系统信息
show_system_info() {
    log_demo "=== 系统信息 ==="
    echo ""
    
    log_info "获取系统信息..."
    curl -s http://localhost:8080/groot/api/rca/info | python3 -m json.tool
    
    echo ""
    wait_for_user
}

# 演示场景1：基本根因分析
demo_basic_rca() {
    log_demo "=== 演示场景1：基本根因分析 ==="
    echo ""
    
    log_info "场景描述："
    echo "  - 初始告警服务: Checkout"
    echo "  - 触发时间: 当前时间"
    echo "  - 分析目标: 找出导致Checkout服务异常的根因"
    echo ""
    
    wait_for_user
    
    log_info "发送根因分析请求..."
    
    RESPONSE=$(curl -s -X POST http://localhost:8080/groot/api/rca/analyze \
        -H "Content-Type: application/json" \
        -d '{
            "initialAlertServices": ["Checkout"],
            "createdBy": "demo-user"
        }')
    
    echo "$RESPONSE" | python3 -m json.tool
    
    # 提取会话ID
    SESSION_ID=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin).get('sessionId', ''))")
    
    if [ -n "$SESSION_ID" ] && [ "$SESSION_ID" != "null" ]; then
        echo ""
        log_info "分析完成，会话ID: $SESSION_ID"
        
        echo ""
        log_info "获取Top-5分析结果..."
        curl -s "http://localhost:8080/groot/api/rca/results/$SESSION_ID/top/5" | python3 -m json.tool
    fi
    
    echo ""
    wait_for_user
}

# 演示场景2：多服务根因分析
demo_multi_service_rca() {
    log_demo "=== 演示场景2：多服务根因分析 ==="
    echo ""
    
    log_info "场景描述："
    echo "  - 初始告警服务: Checkout, Service-A"
    echo "  - 触发时间: 30分钟前"
    echo "  - 分析目标: 分析多服务异常的根本原因"
    echo ""
    
    wait_for_user
    
    log_info "发送多服务根因分析请求..."
    
    # 计算30分钟前的时间
    TRIGGER_TIME=$(date -d "30 minutes ago" -Iseconds | cut -d'+' -f1)
    
    RESPONSE=$(curl -s -X POST http://localhost:8080/groot/api/rca/analyze \
        -H "Content-Type: application/json" \
        -d "{
            \"initialAlertServices\": [\"Checkout\", \"Service-A\"],
            \"triggerTime\": \"$TRIGGER_TIME\",
            \"createdBy\": \"demo-user\"
        }")
    
    echo "$RESPONSE" | python3 -m json.tool
    
    # 提取会话ID
    SESSION_ID=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin).get('sessionId', ''))")
    
    if [ -n "$SESSION_ID" ] && [ "$SESSION_ID" != "null" ]; then
        echo ""
        log_info "分析完成，会话ID: $SESSION_ID"
        
        echo ""
        log_info "获取详细分析结果..."
        curl -s "http://localhost:8080/groot/api/rca/results/$SESSION_ID" | python3 -m json.tool
    fi
    
    echo ""
    wait_for_user
}

# 演示场景3：异步分析
demo_async_rca() {
    log_demo "=== 演示场景3：异步根因分析 ==="
    echo ""
    
    log_info "场景描述："
    echo "  - 使用异步API进行根因分析"
    echo "  - 演示会话状态查询"
    echo "  - 展示结果获取过程"
    echo ""
    
    wait_for_user
    
    log_info "发送异步分析请求..."
    
    SESSION_ID=$(curl -s -X POST http://localhost:8080/groot/api/rca/analyze-async \
        -H "Content-Type: application/json" \
        -d '{
            "initialAlertServices": ["Payment", "Database"],
            "createdBy": "demo-user"
        }')
    
    log_info "获得会话ID: $SESSION_ID"
    
    echo ""
    log_info "查询分析会话状态..."
    
    # 等待分析完成
    for i in {1..10}; do
        echo "检查第 $i 次..."
        SESSION_INFO=$(curl -s "http://localhost:8080/groot/api/rca/session/$SESSION_ID")
        STATUS=$(echo "$SESSION_INFO" | python3 -c "import sys, json; print(json.load(sys.stdin).get('status', ''))")
        
        echo "$SESSION_INFO" | python3 -m json.tool
        
        if [ "$STATUS" = "COMPLETED" ] || [ "$STATUS" = "FAILED" ]; then
            break
        fi
        
        sleep 2
    done
    
    echo ""
    log_info "获取分析结果..."
    curl -s "http://localhost:8080/groot/api/rca/results/$SESSION_ID/top/3" | python3 -m json.tool
    
    echo ""
    wait_for_user
}

# 演示论文示例场景
demo_paper_example() {
    log_demo "=== 演示场景4：论文示例场景 ==="
    echo ""
    
    log_info "场景描述（基于论文图1）："
    echo "  1. Service-E 发生代码部署"
    echo "  2. 导致 Service-E 延迟峰值"
    echo "  3. 传播到 Service-C (同数据中心)"
    echo "  4. 影响 Service-A API调用"
    echo "  5. 最终导致 Checkout 服务超时"
    echo ""
    echo "  预期根因: Service-E 的代码部署事件"
    echo ""
    
    wait_for_user
    
    log_info "生成论文示例场景数据..."
    # 这里可以调用TestDataGenerator的特定方法来生成论文示例场景
    
    log_info "执行根因分析..."
    
    RESPONSE=$(curl -s -X POST http://localhost:8080/groot/api/rca/analyze \
        -H "Content-Type: application/json" \
        -d '{
            "initialAlertServices": ["Checkout"],
            "createdBy": "paper-demo"
        }')
    
    echo "$RESPONSE" | python3 -m json.tool
    
    SESSION_ID=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin).get('sessionId', ''))")
    
    if [ -n "$SESSION_ID" ] && [ "$SESSION_ID" != "null" ]; then
        echo ""
        log_info "分析结果解读："
        echo "  - 查看排名第1的事件是否为代码部署相关"
        echo "  - 验证因果链路是否符合预期"
        echo "  - 检查GrootRank分数和置信度"
        echo ""
        
        curl -s "http://localhost:8080/groot/api/rca/results/$SESSION_ID/top/5" | python3 -m json.tool
    fi
    
    echo ""
    wait_for_user
}

# 显示性能统计
show_performance_stats() {
    log_demo "=== 性能统计 ==="
    echo ""
    
    log_info "系统性能指标："
    echo "  - 目标准确率: Top-1 78%, Top-3 95%"
    echo "  - 目标执行时间: < 5秒"
    echo "  - 支持规模: 5000+ 服务"
    echo ""
    
    log_info "当前系统状态："
    curl -s http://localhost:8080/groot/actuator/health | python3 -m json.tool
    
    echo ""
    wait_for_user
}

# 显示可用的API端点
show_api_endpoints() {
    log_demo "=== API端点列表 ==="
    echo ""
    
    log_info "根因分析API："
    echo "  POST /api/rca/analyze          - 同步根因分析"
    echo "  POST /api/rca/analyze-async    - 异步根因分析"
    echo "  GET  /api/rca/session/{id}     - 获取分析会话"
    echo "  GET  /api/rca/results/{id}     - 获取分析结果"
    echo "  GET  /api/rca/results/{id}/top/{k} - 获取Top-K结果"
    echo ""
    
    log_info "系统API："
    echo "  GET  /api/rca/health           - 健康检查"
    echo "  GET  /api/rca/info             - 系统信息"
    echo ""
    
    log_info "监控端点："
    echo "  GET  /actuator/health          - 应用健康状态"
    echo "  GET  /actuator/metrics         - 系统指标"
    echo ""
    
    if [ -f "logs/groot-rca-system.log" ]; then
        log_info "日志文件："
        echo "  应用日志: logs/groot-rca-system.log"
        echo "  错误日志: logs/groot-rca-system-error.log"
        echo ""
        
        log_info "最近的日志条目："
        tail -n 5 logs/groot-rca-system.log
    fi
    
    echo ""
    wait_for_user
}

# 主菜单
show_menu() {
    clear
    echo -e "${BLUE}================================${NC}"
    echo -e "${BLUE}  Groot根因分析系统 - 演示程序${NC}"
    echo -e "${BLUE}================================${NC}"
    echo ""
    echo "请选择演示场景："
    echo ""
    echo "1. 系统信息"
    echo "2. 基本根因分析"
    echo "3. 多服务根因分析"
    echo "4. 异步根因分析"
    echo "5. 论文示例场景"
    echo "6. 性能统计"
    echo "7. API端点列表"
    echo "8. 退出"
    echo ""
    echo -n "请输入选择 (1-8): "
}

# 主程序
main() {
    log_info "=== Groot根因分析系统演示程序 ==="
    
    # 检查应用状态
    check_application
    
    while true; do
        show_menu
        read -r choice
        
        case $choice in
            1)
                show_system_info
                ;;
            2)
                demo_basic_rca
                ;;
            3)
                demo_multi_service_rca
                ;;
            4)
                demo_async_rca
                ;;
            5)
                demo_paper_example
                ;;
            6)
                show_performance_stats
                ;;
            7)
                show_api_endpoints
                ;;
            8)
                log_info "感谢使用Groot根因分析系统演示程序！"
                exit 0
                ;;
            *)
                log_error "无效选择，请输入1-8之间的数字"
                sleep 2
                ;;
        esac
    done
}

# 检查依赖
check_dependencies() {
    if ! command -v python3 &> /dev/null; then
        log_error "Python3未安装，JSON格式化功能将不可用"
    fi
    
    if ! command -v curl &> /dev/null; then
        log_error "curl未安装，无法执行API调用"
        exit 1
    fi
}

# 启动演示
check_dependencies
main