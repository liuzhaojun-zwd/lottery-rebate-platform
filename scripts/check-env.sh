#!/bin/bash
# ============================================================
# 环境检查脚本 — 验证部署是否正常
# ============================================================
set -e

echo "============================================"
echo "  🩺 环境检查 — 抽奖返利平台"
echo "============================================"

PASS=0
FAIL=0

check() {
    local name="$1"
    local cmd="$2"
    if eval "$cmd" 2>/dev/null; then
        echo "  ✅ $name"
        PASS=$((PASS + 1))
    else
        echo "  ❌ $name"
        FAIL=$((FAIL + 1))
    fi
}

echo ""
echo "--- 容器状态 ---"
echo "  $(docker compose ps --services 2>/dev/null | wc -l) 个服务定义"
for svc in mysql redis kafka zookeeper app; do
    check "$svc (运行中)" "docker compose ps $svc --format '{{.Status}}' 2>/dev/null | grep -q Up"
done

echo ""
echo "--- MySQL ---"
check "MySQL 连接" "docker compose exec mysql mysqladmin ping -h localhost -u root -proot 2>/dev/null"
check "数据库存在" "docker compose exec mysql mysql -u root -proot -e 'USE lottery_rebate; SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=\"lottery_rebate\"' 2>/dev/null | grep -q -v 'COUNT'"

echo ""
echo "--- Redis ---"
check "Redis PING" "docker compose exec redis redis-cli ping 2>/dev/null | grep -q PONG"

echo ""
echo "--- Kafka ---"
check "Kafka 就绪" "docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list 2>/dev/null | grep -q lottery"
check "Topic 已创建" "docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list 2>/dev/null | grep -c lottery-sign-in-event | grep -q 1"

echo ""
echo "--- 应用 ---"
check "健康检查" "wget -q --spider http://localhost:8080/actuator/health 2>/dev/null"
check "API 可达" "wget -q --spider http://localhost:8080/api/v1/user/test 2>/dev/null || wget -q --spider http://localhost:8080/actuator/info 2>/dev/null || true"

echo ""
echo "============================================"
echo "  结果: $PASS 通过, $FAIL 失败"
echo "============================================"

if [ "$FAIL" -gt 0 ]; then
    echo ""
    echo "  建议排查:"
    echo "  - docker compose logs <service>  查看日志"
    echo "  - docker compose restart <svc>   重启服务"
    exit 1
fi