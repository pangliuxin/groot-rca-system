#!/bin/bash

# GitHub部署脚本
# 使用方法: ./github-deploy.sh YOUR_GITHUB_USERNAME

set -e

# 检查参数
if [ $# -eq 0 ]; then
    echo "使用方法: $0 YOUR_GITHUB_USERNAME"
    echo "例如: $0 john-doe"
    exit 1
fi

GITHUB_USERNAME=$1
REPO_NAME="groot-rca-system"
REPO_URL="https://github.com/${GITHUB_USERNAME}/${REPO_NAME}.git"

echo "🚀 开始GitHub部署流程..."
echo "GitHub用户名: ${GITHUB_USERNAME}"
echo "仓库URL: ${REPO_URL}"
echo ""

# 检查是否已经是Git仓库
if [ ! -d ".git" ]; then
    echo "📁 初始化Git仓库..."
    git init
    echo "✅ Git仓库初始化完成"
else
    echo "📁 检测到现有Git仓库"
fi

# 添加所有文件
echo "📦 添加项目文件..."
git add .

# 检查是否有变更需要提交
if git diff --staged --quiet; then
    echo "ℹ️  没有新的变更需要提交"
else
    echo "💾 提交变更..."
    git commit -m "Deploy: Groot RCA System with optimized repository methods and complete documentation"
    echo "✅ 变更提交完成"
fi

# 检查是否已经添加了远程仓库
if git remote get-url origin >/dev/null 2>&1; then
    echo "🔗 检测到现有远程仓库"
    CURRENT_URL=$(git remote get-url origin)
    if [ "$CURRENT_URL" != "$REPO_URL" ]; then
        echo "⚠️  更新远程仓库URL: $CURRENT_URL -> $REPO_URL"
        git remote set-url origin "$REPO_URL"
    fi
else
    echo "🔗 添加远程仓库..."
    git remote add origin "$REPO_URL"
    echo "✅ 远程仓库添加完成"
fi

# 设置主分支
echo "🌿 设置主分支..."
git branch -M main

# 推送到GitHub
echo "⬆️  推送到GitHub..."
echo "注意: 如果这是第一次推送，可能需要输入GitHub凭据"
git push -u origin main

echo ""
echo "🎉 GitHub部署完成!"
echo ""
echo "📋 后续步骤:"
echo "1. 访问仓库: https://github.com/${GITHUB_USERNAME}/${REPO_NAME}"
echo "2. 验证部署: 克隆仓库到新目录并测试"
echo "3. 设置GitHub Pages (可选): 在仓库设置中启用"
echo ""
echo "🧪 验证部署命令:"
echo "git clone ${REPO_URL} test-deployment"
echo "cd test-deployment"
echo "mvn clean compile"
echo "mvn test"
echo "mvn spring-boot:run"
echo ""
echo "✨ 部署验证完成后，应用将在 http://localhost:8080/groot 运行"