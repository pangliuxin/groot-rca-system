#!/bin/bash

# Groot系统快速部署脚本
# 一键完成环境检查、构建、部署和验证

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

log_step() {
    echo -e "${CYAN}[STEP]${NC} $1"
}

# 显示帮助信息
show_help() {
    echo "Groot系统快速部署脚本"
    echo ""
    echo "用法: $0 [选项]"
    echo ""
    echo "选项:"
    echo "  -h, --help          显示帮助信息"
    echo "  -p, --profile       指定运行环境 (dev|prod，默认: dev)"
    echo "  -s, --skip-build    跳过构建步骤"
    echo "  -v, --verify        部署后运行验证"
    echo "  -d, --demo          部署后运行演示"
    echo ""
    echo "示例:"
    echo "  $0                  # 快速部署开发环境"
    echo "  $0 -p prod          # 部署生产环境"
    echo "  $0 -v -d            # 部署并运行验证和演示"
}

# 检查环境依赖
check_dependencies() {
    log_step "检查环境依赖..."
    
    # 检查Java
    if ! command -v java &> /dev/null; then
        log_error "Java未安装，请先安装Java 11或更高版本"
        exit 1
    fi
    
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | awk -F '.' '{print $1}')
    if [ "$JAVA_VERSION" -lt 11 ]; then
        log_error "Java版本过低 (当前: $JAVA_VERSION, 需要: 11+)"
        exit 1
    fi
    log_info "Java版本检查通过: $JAVA_VERSION"
    
    # 检查Maven
    if ! command -v mvn &> /dev/null; then
        log_error "Maven未安装，请先安装Maven 3.6或更高版本"
        exit 1
    fi
    log_info "Maven检查通过"
    
    # 设置JAVA_HOME
    if [ -z "$JAVA_HOME" ]; then
        export JAVA_HOME=$(dirname $(dirname $(readlink -f $(which java))))
        log_info "自动设置JAVA_HOME: $JAVA_HOME"
    fi
    
    # 检查端口占用
    if netstat -tuln 2>/dev/null | grep -q ':8080 '; then
        log_warn "端口8080已被占用，请先停止占用进程或使用其他端口"
        log_info "可以使用以下命令查看占用进程: lsof -i :8080"
    fi
}

# 准备项目
prepare_project() {
    log_step "准备项目环境..."
    
    # 创建必要目录
    mkdir -p logs data config
    
    # 设置脚本权限
    chmod +x start.sh demo.sh deploy-verify.sh 2>/dev/null || true
    
    log_info "项目环境准备完成"
}

# 构建项目
build_project() {
    if [ "$SKIP_BUILD" = true ]; then
        log_info "跳过构建步骤"
        return 0
    fi
    
    log_step "构建项目..."
    
    # 清理并编译
    log_info "编译项目..."
    if ! mvn clean compile -q; then
        log_error "项目编译失败"
        exit 1
    fi
    
    # 运行测试
    log_info "运行测试..."
    if ! mvn test -q; then
        log_warn "测试失败，但继续构建"
    fi
    
    # 打包应用
    log_info "打包应用..."
    if ! mvn package -DskipTests -q; then
        log_error "应用打包失败"
        exit 1
    fi
    
    log_info "项目构建完成"
}

# 部署应用
deploy_application() {
    log_step "部署应用..."
    
    # 停止现有应用
    log_info "停止现有应用实例..."
    ./start.sh --stop 2>/dev/null || true
    sleep 2
    
    # 启动应用
    log_info "启动应用 (环境: $PROFILE)..."
    if [ "$PROFILE" = "prod" ]; then
        ./start.sh -p prod -b
    else
        ./start.sh -b
    fi
    
    # 等待应用启动
    log_info "等待应用启动..."
    for i in {1..60}; do
        if curl -f http://localhost:8080/groot/api/rca/health > /dev/null 2>&1; then
            log_info "应用启动成功！"
            return 0
        fi
        sleep 1
        echo -n "."
    done
    
    echo ""
    log_error "应用启动超时"
    exit 1
}

# 显示部署信息
show_deployment_info() {
    log_step "部署信息"
    
    echo ""
    echo "=================================="
    echo "      Groot系统部署完成"
    echo "=================================="
    echo ""
    echo "访问地址:"
    echo "  应用主页: http://localhost:8080/groot"
    echo "  健康检查: http://localhost:8080/groot/api/rca/health"
    echo "  系统信息: http://localhost:8080/groot/api/rca/info"
    
    if [ "$PROFILE" = "dev" ]; then
        echo "  H2控制台: http://localhost:8080/groot/h2-console"
    fi
    
    echo ""
    echo "管理命令:"
    echo "  启动应用: ./start.sh"
    echo "  停止应用: ./start.sh --stop"
    echo "  运行演示: ./demo.sh"
    echo "  部署验证: ./deploy-verify.sh"
    echo ""
    
    # 显示系统状态
    SYSTEM_INFO=$(curl -s http://localhost:8080/groot/api/rca/info 2>/dev/null)
    if [ $? -eq 0 ]; then
        echo "系统状态:"
        echo "$SYSTEM_INFO" | python3 -m json.tool 2>/dev/null || echo "$SYSTEM_INFO"
    fi
}

# 运行验证
run_verification() {
    if [ "$RUN_VERIFY" = true ]; then
        log_step "运行部署验证..."
        if [ -f deploy-verify.sh ]; then
            ./deploy-verify.sh
        else
            log_warn "验证脚本不存在，跳过验证"
        fi
    fi
}

# 运行演示
run_demo() {
    if [ "$RUN_DEMO" = true ]; then
        log_step "启动演示程序..."
        if [ -f demo.sh ]; then
            echo "演示程序将在3秒后启动..."
            sleep 3
            ./demo.sh
        else
            log_warn "演示脚本不存在，跳过演示"
        fi
    fi
}

# 默认参数
PROFILE="dev"
SKIP_BUILD=false
RUN_VERIFY=false
RUN_DEMO=false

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
        -s|--skip-build)
            SKIP_BUILD=true
            shift
            ;;
        -v|--verify)
            RUN_VERIFY=true
            shift
            ;;
        -d|--demo)
            RUN_DEMO=true
            shift
            ;;
        *)
            log_error "未知参数: $1"
            show_help
            exit 1
            ;;
    esac
done

# 验证参数
if [[ ! "$PROFILE" =~ ^(dev|prod)$ ]]; then
    log_error "无效的运行环境: $PROFILE (支持: dev, prod)"
    exit 1
fi

# 主函数
main() {
    echo "=================================="
    echo "    Groot系统快速部署脚本"
    echo "=================================="
    echo "环境: $PROFILE"
    echo "跳过构建: $SKIP_BUILD"
    echo "运行验证: $RUN_VERIFY"
    echo "运行演示: $RUN_DEMO"
    echo "=================================="
    echo ""
    
    # 执行部署步骤
    check_dependencies
    prepare_project
    build_project
    deploy_application
    show_deployment_info
    run_verification
    run_demo
    
    log_info "快速部署完成！"
}

# 执行主函数
main "$@"