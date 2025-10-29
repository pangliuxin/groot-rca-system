#!/bin/bash

# Groot根因分析系统启动脚本

# 设置脚本执行目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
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

log_debug() {
    echo -e "${BLUE}[DEBUG]${NC} $1"
}

# 显示帮助信息
show_help() {
    echo "Groot根因分析系统启动脚本"
    echo ""
    echo "用法: $0 [选项]"
    echo ""
    echo "选项:"
    echo "  -h, --help          显示帮助信息"
    echo "  -p, --profile       指定运行环境 (dev|test|prod，默认: dev)"
    echo "  -m, --memory        指定JVM内存大小 (默认: 2g)"
    echo "  -d, --debug         启用调试模式"
    echo "  -b, --build         构建项目后启动"
    echo "  -c, --clean         清理构建后启动"
    echo "  -t, --test          运行测试"
    echo "  -s, --stop          停止运行中的应用"
    echo ""
    echo "示例:"
    echo "  $0                  # 使用默认配置启动"
    echo "  $0 -p prod -m 4g    # 生产环境启动，使用4GB内存"
    echo "  $0 -b -d            # 构建项目并以调试模式启动"
    echo "  $0 -t               # 运行测试"
    echo "  $0 -s               # 停止应用"
}

# 检查Java环境
check_java() {
    if ! command -v java &> /dev/null; then
        log_error "Java未安装或未在PATH中找到"
        log_info "请安装Java 11或更高版本"
        exit 1
    fi
    
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | awk -F '.' '{print $1}')
    if [ "$JAVA_VERSION" -lt 11 ]; then
        log_error "Java版本过低，需要Java 11或更高版本"
        exit 1
    fi
    
    log_info "Java版本检查通过: $(java -version 2>&1 | head -n 1)"
}

# 检查Maven环境
check_maven() {
    if ! command -v mvn &> /dev/null; then
        log_error "Maven未安装或未在PATH中找到"
        log_info "请安装Maven 3.6或更高版本"
        exit 1
    fi
    
    log_info "Maven版本: $(mvn -version | head -n 1)"
}

# 创建必要的目录
create_directories() {
    log_info "创建必要的目录..."
    mkdir -p logs
    mkdir -p data
    mkdir -p config
}

# 构建项目
build_project() {
    log_info "开始构建项目..."
    if [ "$CLEAN_BUILD" = true ]; then
        mvn clean compile
    else
        mvn compile
    fi
    
    if [ $? -ne 0 ]; then
        log_error "项目构建失败"
        exit 1
    fi
    
    log_info "项目构建成功"
}

# 运行测试
run_tests() {
    log_info "开始运行测试..."
    mvn test
    
    if [ $? -ne 0 ]; then
        log_error "测试执行失败"
        exit 1
    fi
    
    log_info "测试执行成功"
}

# 停止应用
stop_application() {
    log_info "正在停止Groot应用..."
    
    # 查找运行中的Java进程
    PIDS=$(ps aux | grep "groot-rca-system" | grep -v grep | awk '{print $2}')
    
    if [ -z "$PIDS" ]; then
        log_warn "未找到运行中的Groot应用"
        return
    fi
    
    for PID in $PIDS; do
        log_info "停止进程 PID: $PID"
        kill -TERM $PID
        
        # 等待进程优雅关闭
        for i in {1..30}; do
            if ! kill -0 $PID 2>/dev/null; then
                log_info "进程 $PID 已停止"
                break
            fi
            sleep 1
        done
        
        # 如果进程仍在运行，强制杀死
        if kill -0 $PID 2>/dev/null; then
            log_warn "强制停止进程 $PID"
            kill -KILL $PID
        fi
    done
    
    log_info "Groot应用已停止"
}

# 启动应用
start_application() {
    log_info "正在启动Groot根因分析系统..."
    log_info "运行环境: $PROFILE"
    log_info "JVM内存: $MEMORY"
    
    # JVM参数
    JVM_OPTS="-Xmx$MEMORY -Xms$MEMORY"
    JVM_OPTS="$JVM_OPTS -XX:+UseG1GC"
    JVM_OPTS="$JVM_OPTS -XX:MaxGCPauseMillis=200"
    JVM_OPTS="$JVM_OPTS -XX:+UnlockExperimentalVMOptions"
    JVM_OPTS="$JVM_OPTS -XX:+UseCGroupMemoryLimitForHeap"
    
    # 调试参数
    if [ "$DEBUG_MODE" = true ]; then
        JVM_OPTS="$JVM_OPTS -Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
        log_info "调试模式已启用，调试端口: 5005"
    fi
    
    # Spring Boot参数
    SPRING_OPTS="--spring.profiles.active=$PROFILE"
    
    if [ "$DEBUG_MODE" = true ]; then
        SPRING_OPTS="$SPRING_OPTS --logging.level.com.groot=DEBUG"
    fi
    
    # 启动命令
    JAVA_CMD="java $JVM_OPTS -jar target/groot-rca-system-1.0.0.jar $SPRING_OPTS"
    
    log_info "启动命令: $JAVA_CMD"
    log_info "日志文件: logs/groot-rca-system.log"
    log_info "应用地址: http://localhost:8080/groot"
    
    if [ "$PROFILE" = "dev" ] || [ "$PROFILE" = "test" ]; then
        log_info "H2控制台: http://localhost:8080/groot/h2-console"
    fi
    
    # 后台启动
    nohup $JAVA_CMD > logs/startup.log 2>&1 &
    APP_PID=$!
    
    echo $APP_PID > groot.pid
    log_info "应用已启动，PID: $APP_PID"
    
    # 等待应用启动
    log_info "等待应用启动..."
    for i in {1..60}; do
        if curl -s http://localhost:8080/groot/api/rca/health > /dev/null 2>&1; then
            log_info "应用启动成功！"
            log_info "健康检查: http://localhost:8080/groot/api/rca/health"
            return 0
        fi
        sleep 2
        echo -n "."
    done
    
    echo ""
    log_error "应用启动超时，请检查日志文件"
    log_info "启动日志: logs/startup.log"
    log_info "应用日志: logs/groot-rca-system.log"
    exit 1
}

# 显示状态
show_status() {
    if [ -f groot.pid ]; then
        PID=$(cat groot.pid)
        if kill -0 $PID 2>/dev/null; then
            log_info "Groot应用正在运行，PID: $PID"
            log_info "应用地址: http://localhost:8080/groot"
            
            # 显示内存使用情况
            MEMORY_USAGE=$(ps -p $PID -o pid,vsz,rss,pmem --no-headers)
            log_info "内存使用: $MEMORY_USAGE"
        else
            log_warn "PID文件存在但进程未运行"
            rm -f groot.pid
        fi
    else
        log_info "Groot应用未运行"
    fi
}

# 默认参数
PROFILE="dev"
MEMORY="2g"
DEBUG_MODE=false
BUILD_PROJECT=false
CLEAN_BUILD=false
RUN_TESTS=false
STOP_APP=false

# 解析命令行参数
while [[ $# -gt 0 ]]; do
    case $1 in
        -h|--help)
            show_help
            exit 0
            ;;
        -p|--profile)
            PROFILE="$2"
            shift 2
            ;;
        -m|--memory)
            MEMORY="$2"
            shift 2
            ;;
        -d|--debug)
            DEBUG_MODE=true
            shift
            ;;
        -b|--build)
            BUILD_PROJECT=true
            shift
            ;;
        -c|--clean)
            CLEAN_BUILD=true
            BUILD_PROJECT=true
            shift
            ;;
        -t|--test)
            RUN_TESTS=true
            shift
            ;;
        -s|--stop)
            STOP_APP=true
            shift
            ;;
        --status)
            show_status
            exit 0
            ;;
        *)
            log_error "未知参数: $1"
            show_help
            exit 1
            ;;
    esac
done

# 验证环境配置
if [[ ! "$PROFILE" =~ ^(dev|test|prod)$ ]]; then
    log_error "无效的运行环境: $PROFILE (支持: dev, test, prod)"
    exit 1
fi

# 主流程
main() {
    log_info "=== Groot根因分析系统启动脚本 ==="
    
    # 停止应用
    if [ "$STOP_APP" = true ]; then
        stop_application
        exit 0
    fi
    
    # 检查环境
    check_java
    check_maven
    create_directories
    
    # 运行测试
    if [ "$RUN_TESTS" = true ]; then
        run_tests
        exit 0
    fi
    
    # 构建项目
    if [ "$BUILD_PROJECT" = true ]; then
        build_project
    fi
    
    # 检查JAR文件是否存在
    if [ ! -f "target/groot-rca-system-1.0.0.jar" ]; then
        log_warn "JAR文件不存在，开始构建项目..."
        mvn clean package -DskipTests
        
        if [ $? -ne 0 ]; then
            log_error "项目构建失败"
            exit 1
        fi
    fi
    
    # 停止已运行的应用
    stop_application
    
    # 启动应用
    start_application
    
    log_info "=== 启动完成 ==="
}

# 执行主流程
main