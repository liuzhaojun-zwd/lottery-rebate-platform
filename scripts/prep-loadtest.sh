#!/bin/bash
# 压测数据准备：批量创建用户 + 充值积分
set -e

echo "📝 准备压测数据..."
BASE_URL="http://localhost:8080"
ACTIVITY_ID="ACT_TEST_001"

# 1. 创建 200 个测试用户，每人充值 1000 积分
echo "   创建测试用户..."
for i in $(seq 1 200); do
    USER_ID="ltuser_$(printf '%04d' $i)"
    curl -s -X POST "$BASE_URL/api/v1/user" \
      -H 'Content-Type: application/json' \
      -d "{\"userId\":\"$USER_ID\",\"nickname\":\"load_$i\",\"phone\":\"1380000$(printf '%04d' $i)\"}" \
      -o /dev/null -w "%{http_code}" 2>/dev/null

    # 每人签到一次拿 10 积分（给初始余额）
    curl -s -X POST "$BASE_URL/api/v1/signin" \
      -H 'Content-Type: application/json' \
      -d "{\"userId\":\"$USER_ID\"}" \
      -o /dev/null -w "%{http_code}" 2>/dev/null

    if [ $((i % 50)) -eq 0 ]; then
        echo "   ... $i/200 users prepared"
    fi
done
# 等 Kafka 消费完签到积分
sleep 3

# 给用户充值更多积分（直接调 signin 会报重复签到，直接 SQL 注入）
echo "   充值积分..."
cd "$(dirname "$0")/.."
sudo docker compose exec -T mysql mysql -u root -proot lottery_rebate <<SQL
UPDATE account SET balance = 1000 WHERE user_id LIKE 'ltuser_%';
SQL

echo "✅ 压测数据准备完成 (200 users, 1000 points each)"
echo "   活动ID: $ACTIVITY_ID"