#!/bin/bash
# ============================================================
# 抽奖返利平台 — 本地开发启动脚本
# 1. 构建项目
# 2. 启动 Docker Compose 环境
# 3. 等待服务就绪
# ============================================================
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_DIR"

echo "============================================"
echo "  🎰 抽奖返利平台 — 本地部署启动"
echo "============================================"

# 1. 项目构建
echo ""
echo "[1/4] 构建项目..."
mvn clean package -DskipTests -q
echo "  ✅ 构建完成"

# 2. 启动环境
echo ""
echo "[2/4] 启动环境 (MySQL + Redis + Kafka)..."
docker compose up -d mysql redis zookeeper kafka kafka-init
echo "  ⏳ 等待中间件就绪..."
sleep 10

# 3. 构建并启动应用
echo ""
echo "[3/4] 构建并启动应用镜像..."
docker compose build app
docker compose up -d app
echo "  ⏳ 等待应用就绪..."

# 4. 等待健康检查
echo ""
echo "[4/4] 等待健康检查通过..."
for i in {1..30}; do
    if docker compose exec app wget -q --spider http://localhost:8080/actuator/health 2>/dev/null; then
        echo "  ✅ 应用已就绪: http://localhost:8080"
        break
    fi
    sleep 2
    echo "  ⏳ 等待中... ($i)"
done

echo ""
echo "============================================"
echo "  🎉 部署完成！"
echo "============================================"
echo ""
echo "  服务列表:"
echo "  ┌──────────────┬──────────────────────────┐"
echo "  │ 应用 API     │ http://localhost:8080     │"
echo "  │ MySQL        │ localhost:3306            │"
echo "  │ Redis        │ localhost:6379            │"
echo "  │ Kafka        │ localhost:9092            │"
echo "  └──────────────┴──────────────────────────┘"
echo ""
echo "  常用命令:"
echo "  docker compose logs -f app    # 查看应用日志"
echo "  docker compose down           # 停止所有服务"
echo "  docker compose restart app    # 重启应用"
echo "  ./scripts/rebuild.sh          # 快速重新构建+部署"