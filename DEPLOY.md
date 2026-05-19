# 抽奖返利平台 — 生产部署手册

> **版本**: 1.0.0-SNAPSHOT | **技术栈**: Spring Boot 3.2 / MySQL 8 / Redis 7 / Kafka 7.7

---

## 目录

1. [环境要求](#1-环境要求)
2. [快速部署（Docker Compose）](#2-快速部署docker-compose)
3. [手动部署（生产环境）](#3-手动部署生产环境)
4. [配置说明](#4-配置说明)
5. [服务启停](#5-服务启停)
6. [健康检查与监控](#6-健康检查与监控)
7. [日志管理](#7-日志管理)
8. [备份与恢复](#8-备份与恢复)
9. [常见问题](#9-常见问题)
10. [性能基准](#10-性能基准)

---

## 1. 环境要求

### 最低配置（开发/测试）

| 组件 | 规格 | 备注 |
|------|------|------|
| CPU | 2 核 | x86_64 或 ARM64 |
| 内存 | 4 GB | Docker 容器合计约 1.5GB |
| 磁盘 | 20 GB | 含日志和 Docker 镜像 |
| Docker | 24+ | 含 Compose V2 插件 |
| 网络 | 内网互通 | 各服务间延时 <1ms |

### 推荐配置（生产）

| 组件 | 规格 | 说明 |
|------|------|------|
| CPU | **8 核** | 抽奖链路 CPU 密集型 |
| 内存 | **16 GB** | JVM 堆 6G + 系统余量 |
| 磁盘 | **100 GB SSD** | MySQL 数据 + Kafka 日志 |
| Docker | 24+ | 生产推荐 K8s 或 Compose |
| 数据库 | **MySQL 8.0** | 主从复制 + 每日备份 |
| 缓存 | **Redis 7** | Sentinel 3节点高可用 |
| 消息队列 | **Kafka 7.7** | 3 Broker 集群 |

---

## 2. 快速部署（Docker Compose）

### 2.1 一键部署

```bash
# 克隆代码
git clone <repo-url> lottery-rebate-platform
cd lottery-rebate-platform

# 确保 scripts 可执行
chmod +x scripts/*.sh

# 一键构建+启动
./scripts/start-local.sh
```

### 2.2 分步部署

```bash
# 1. 构建项目
mvn clean package -DskipTests

# 2. 构建 Docker 镜像
docker compose build app

# 3. 启动中间件
docker compose up -d mysql redis zookeeper kafka

# 4. 等待就绪后创建 Kafka Topic
docker compose up -d kafka-init

# 5. 启动应用
docker compose up -d app

# 6. 启动监控
docker compose up -d prometheus grafana
```

### 2.3 验证部署

```bash
# 健康检查
curl http://localhost:8080/actuator/health

# 注册测试用户
curl -X POST http://localhost:8080/api/v1/user \
  -H 'Content-Type: application/json' \
  -d '{"userId":"admin001","nickname":"管理员","phone":"13800138000"}'

# 查看所有服务状态
./scripts/check-env.sh
```

### 2.4 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| 抽奖应用 | **8080** | REST API + Actuator |
| MySQL | 3306 | 数据库 |
| Redis | 6379 | 缓存 |
| Kafka | 9092 | 消息队列 |
| Zookeeper | 2181 | Kafka 协调 |
| Prometheus | 9090 | 监控采集 |
| Grafana | **3000** | 可视化面板（admin/admin123） |

---

## 3. 手动部署（生产环境）

### 3.1 数据库初始化

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS lottery_rebate
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

-- 导入表结构
mysql -u root -p lottery_rebate < lottery-infrastructure/src/main/resources/schema.sql

-- 导入测试数据（首次部署可选）
mysql -u root -p lottery_rebate < lottery-infrastructure/src/main/resources/test-data.sql

-- 创建应用账号
CREATE USER 'lottery_app'@'%' IDENTIFIED BY '<strong-password>';
GRANT SELECT, INSERT, UPDATE, DELETE ON lottery_rebate.* TO 'lottery_app'@'%';
```

### 3.2 配置 Kafka Topics

```bash
# 手动创建核心 Topic（若未自动创建）
kafka-topics --bootstrap-server localhost:9092 --create \
  --topic lottery-sign-in-event --partitions 3 --replication-factor 3

kafka-topics --bootstrap-server localhost:9092 --create \
  --topic lottery-draw-cost --partitions 3 --replication-factor 3

kafka-topics --bootstrap-server localhost:9092 --create \
  --topic lottery-draw-return --partitions 3 --replication-factor 3

kafka-topics --bootstrap-server localhost:9092 --create \
  --topic lottery-rebate-approved --partitions 3 --replication-factor 3

kafka-topics --bootstrap-server localhost:9092 --create \
  --topic lottery-rebate-refund --partitions 3 --replication-factor 3
```

### 3.3 应用 JAR 启动

```bash
# 构建
mvn clean package -DskipTests

# 直接运行
java -jar lottery-bootstrap/target/lottery-bootstrap-*.jar \
  --spring.datasource.url="jdbc:mysql://prod-db:3306/lottery_rebate?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai" \
  --spring.datasource.username=lottery_app \
  --spring.datasource.password=<strong-password> \
  --spring.data.redis.host=prod-redis \
  --spring.kafka.bootstrap-servers=prod-kafka1:9092,prod-kafka2:9092,prod-kafka3:9092

# 或使用环境变量
export SPRING_DATASOURCE_URL=jdbc:mysql://prod-db:3306/lottery_rebate?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
export SPRING_DATASOURCE_USERNAME=lottery_app
export SPRING_DATASOURCE_PASSWORD=<strong-password>
java -jar lottery-bootstrap/target/lottery-bootstrap-*.jar
```

### 3.4 Systemd 服务（生产推荐）

```ini
# /etc/systemd/system/lottery.service
[Unit]
Description=抽奖返利平台
After=network.target mysql.service redis.service kafka.service

[Service]
Type=simple
User=lottery
WorkingDirectory=/opt/lottery
ExecStart=/usr/bin/java -jar /opt/lottery/app.jar
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal
Environment=SPRING_PROFILES_ACTIVE=prod
Environment=SPRING_DATASOURCE_URL=jdbc:mysql://...
Environment=SPRING_DATASOURCE_USERNAME=lottery_app
Environment=SPRING_DATASOURCE_PASSWORD=<strong-password>
LimitNOFILE=65536

[Install]
WantedBy=multi-user.target
```

```bash
# 启用服务
sudo systemctl daemon-reload
sudo systemctl enable lottery
sudo systemctl start lottery
sudo systemctl status lottery
```

---

## 4. 配置说明

### 4.1 关键配置项

```yaml
# application-prod.yml
spring:
  datasource:
    hikari:
      maximum-pool-size: 100          # 生产推荐 100
      minimum-idle: 20                # 最小空闲连接
      connection-timeout: 3000        # 3秒超时
      max-lifetime: 600000            # 10分钟

  kafka:
    producer:
      acks: all                       # 最强一致性保障
      retries: 10
      enable-idempotence: true        # 幂等生产者
    consumer:
      enable-auto-commit: false       # 手动提交偏移
      properties:
        isolation.level: read_committed # 事务隔离

resilience4j:
  circuitbreaker:
    instances:
      redis-cache:
        sliding-window-size: 10       # 10次滑动窗口
        failure-rate-threshold: 50    # 50% 失败率触发熔断
        wait-duration-in-open-state: 30s
```

### 4.2 JVM 参数

```bash
# 生产 JVM 调优
java -jar app.jar \
  -Xms6g -Xmx6g \
  -XX:+UseZGC \
  -XX:MaxGCPauseMillis=10 \
  -XX:+ParallelRefProcEnabled \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/var/log/lottery/heapdump.hprof
```

---

## 5. 服务启停

### Docker Compose 环境

```bash
# 启动全部
docker compose up -d

# 启动特定服务
docker compose up -d mysql redis kafka

# 重启应用（不改配置）
docker compose restart app

# 重新构建并部署（代码变更后）
./scripts/rebuild.sh

# 停止全部并清理数据
docker compose down -v

# 查看日志
docker compose logs -f app
docker compose logs -f kafka
```

### 生产环境

```bash
# 查看服务状态
systemctl status lottery

# 重启
sudo systemctl restart lottery

# 查看日志
journalctl -u lottery -f
tail -f /var/log/lottery/app.log
```

---

## 6. 健康检查与监控

### 6.1 Actuator 端点

```bash
# 基础健康
curl http://localhost:8080/actuator/health

# Prometheus 指标
curl http://localhost:8080/actuator/prometheus

# 应用信息
curl http://localhost:8080/actuator/info

# 线程转储
curl http://localhost:8080/actuator/threaddump
```

### 6.2 Prometheus 业务指标

| 指标 | 类型 | 说明 |
|------|------|------|
| `lottery_draw_total` | Counter | 抽奖总次数 |
| `lottery_draw_latency_seconds` | Timer | 抽奖耗时分位数（P50/P90/P99） |
| `lottery_draw_guarantee_hit_total` | Counter | 保底触发次数 |
| `lottery_draw_degrade_total{reason="..."}` | Counter | 降级事件次数 |
| `lottery_signin_total` | Counter | 签到总次数 |
| `lottery_rebate_total{type="..."}` | Counter | 返利操作次数 |
| `lottery_kafka_event_total{topic="..."}` | Counter | Kafka 事件发送量 |
| `lottery_redis_cache{result="hit\|miss"}` | Counter | Redis 缓存命中/未命中 |

### 6.3 Grafana 面板

部署后自动预配：
- **URL**: http://localhost:3000
- **账号**: admin / admin123
- **面板**: "抽奖返利平台 — 业务监控"
  - 抽奖 QPS
  - 延迟 P50/P90/P99
  - 保底触发趋势
  - 签到 QPS
  - 降级事件
  - Kafka 事件速率

### 6.4 告警规则（Prometheus）

```yaml
# prometheus/alert-rules.yml
groups:
  - name: lottery-alerts
    rules:
      - alert: HighDrawLatency
        expr: lottery_draw_latency_seconds{quantile="0.99"} > 0.2
        for: 1m
        labels: { severity: warning }
        annotations: { summary: "抽奖 P99 延迟超过 200ms" }

      - alert: DegradeTriggered
        expr: rate(lottery_draw_degrade_total[5m]) > 0
        for: 1m
        labels: { severity: critical }
        annotations: { summary: "系统降级已触发" }

      - alert: LowBalance
        expr: lottery_draw_total - lottery_draw_guarantee_hit_total > 1000
        for: 5m
        labels: { severity: info }
        annotations: { summary: "抽奖活跃度高" }
```

---

## 7. 日志管理

### 应用日志

```yaml
# logback-spring.xml 配置
logging:
  file:
    path: /var/log/lottery
    name: ${logging.file.path}/app.log
  level:
    com.lottery: INFO
    org.springframework.kafka: WARN
    org.mybatis: WARN

# 日志轮转（默认按天）
logback:
  rolling-policy:
    max-history: 30
    max-file-size: 100MB
```

### 查看日志

```bash
# 实时跟踪
tail -f /var/log/lottery/app.log

# 按关键字搜索
grep "ERROR" /var/log/lottery/app.log | tail -20

# 按时间范围
journalctl -u lottery --since "2026-05-19 10:00" --until "2026-05-19 11:00"
```

### 访问日志

应用本身不产生访问日志（由反向代理如 Nginx 负责）。

---

## 8. 备份与恢复

### 数据库备份

```bash
# 每日备份（crontab）
0 3 * * * /usr/bin/mysqldump -u root -p lottery_rebate \
  --single-transaction --routines --triggers \
  | gzip > /backup/mysql/lottery_$(date +\%Y\%m\%d).sql.gz

# 保留 30 天
0 4 * * * find /backup/mysql -name "*.sql.gz" -mtime +30 -delete
```

### 数据恢复

```bash
# 恢复最新备份
gunzip -c /backup/mysql/lottery_20260519.sql.gz | mysql -u root -p lottery_rebate
```

### Docker 数据卷备份

```bash
# 备份 MySQL 数据卷
docker run --rm -v lottery-rebate-platform_mysql-data:/source -v /backup:/dest \
  alpine tar czf /dest/mysql-data-$(date +%Y%m%d).tar.gz -C /source .
```

---

## 9. 常见问题

### Q: 应用启动后一直 Restarting

**原因**: 依赖的中间件未就绪或配置错误

**排查**:
```bash
# 1. 查看日志
docker logs lottery-app --tail 50

# 2. 检查各中间件健康状态
curl -s http://localhost:8080/actuator/health | python3 -m json.tool

# 3. 常见错误与解决
#    "Unsupported character encoding 'utf8mb4'" → JDBC URL 用 UTF-8 而非 utf8mb4
#    "ActivityPoolManager bean not found" → 确认 LotteryConfig 配置了 @Bean
#    "Redis AUTH called without password" → Redis 无密码则清除 password 配置
```

### Q: Redis 降级触发

**症状**: 抽奖延迟升高，日志出现 CircuitBreaker 日志

**处理**:
```bash
# 1. 检查 Redis 状态
docker compose exec redis redis-cli ping

# 2. 查看熔断器状态
curl http://localhost:8080/actuator/health | grep redis

# 3. 恢复后自动半开探测，无需人工干预
```

### Q: Kafka 消息积压

**症状**: 签到积分或返利长时间不到账

**排查**:
```bash
# 1. 查看消费者组状态
docker compose exec kafka kafka-consumer-groups \
  --bootstrap-server localhost:9092 \
  --group lottery-account-group --describe

# 2. 检查 pending_event_log 表是否有待发送事件
docker compose exec mysql mysql -u root -proot lottery_rebate \
  -e "SELECT COUNT(*) FROM pending_event_log WHERE status=0"

# 3. 重启消费者
docker compose restart app
```

### Q: 积分余额不一致

**处理**: 运行对账任务（每 5 分钟自动执行，也可手动触发）

```sql
-- 手动对账：比较 Redis 余额 vs DB 流水汇总
SELECT user_id, SUM(amount) AS calc_balance
FROM account_tx_log
GROUP BY user_id
HAVING calc_balance != (
  SELECT balance FROM account WHERE account.user_id = account_tx_log.user_id
);
```

---

## 10. 性能基准

> 以下数据基于 **4C7G** 测试环境（非生产），反映资源受限下的能力。

### 抽奖链路（POST /api/v1/lottery/draw）

| 并发 | QPS | P50 | P90 | P99 | 失败率 |
|:---:|:---:|:---:|:---:|:---:|:-----:|
| 10 | 919 | 13ms | 21ms | 33ms | 0% |
| 50 | 924 | 55ms | 108ms | 200ms | 0% |
| 100 | 931 | 97ms | 145ms | 213ms | 0% |

### 生产预期（8C16G）

| 指标 | 预期值 |
|------|--------|
| 抽奖 QPS | 5000+ |
| P50 延迟 | <30ms |
| P99 延迟 | <100ms |
| 错误率 | <0.01% |
| 数据库连接池 | 100 |
| Redis 连接池 | 64 |

---

*文档版本: 1.0 | 生成时间: 2026-05-19*