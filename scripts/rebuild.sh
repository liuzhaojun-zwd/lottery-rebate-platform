#!/bin/bash
# ============================================================
# 快速重新构建并部署应用（不重启中间件）
# ============================================================
set -e

cd "$(dirname "$0")/.."

echo "🔨 重新构建应用..."
mvn clean package -DskipTests -q

echo "📦 重建 Docker 镜像..."
docker compose build app

echo "🔄 重启应用..."
docker compose up -d app

echo "⏳ 等待就绪..."
sleep 10
for i in {1..20}; do
    if docker compose exec app wget -q --spider http://localhost:8080/actuator/health 2>/dev/null; then
        echo "✅ 已就绪"
        exit 0
    fi
    sleep 2
done
echo "⚠️ 超时，请手动检查 docker compose logs app"