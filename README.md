# 🎰 LuckyDraw · 抽奖返利平台

> **签到 → 积分 → 抽奖 → 返利兑换** — 闭环提升用户活跃度与粘性
>
> DDD 模块化单体 · Spring Boot 3.2 · 2,000+ 行 Java · 14 张表 · 全链路压测

---

## 目录

- [功能特性](#功能特性)
- [技术栈](#技术栈)
- [架构总览](#架构总览)
- [快速开始](#快速开始)
- [API 文档](#api-文档)
- [项目结构](#项目结构)
- [更多文档](#更多文档)

---

## 功能特性

### 🎯 核心业务闭环

```
           ┌─────────┐
           │  签到    │ ← 每日签到，连续5天双倍积分
           └────┬────┘
                │ +10 分
                ▼
           ┌─────────┐
           │  积分池  │ ← 统一积分账户，来源透明
           └────┬────┘
         ┌──────┴──────┐
         ▼              ▼
   ┌─────────┐    ┌──────────┐
   │  抽奖    │    │  返利兑换 │ ← 商品兑换、积分红包
   └────┬────┘    └──────────┘
        │ 中奖返还积分
        └─────────→ 继续活跃
```

### 🔑 关键机制

| 功能 | 说明 |
|------|------|
| **签到** | 每日签到 +10 分，连续 5 天触发双倍（+20 分），断签重置 |
| **抽奖** | 消耗积分转动幸运大转盘，Alias O(1) 概率引擎实时算奖 |
| **保底机制** | 积分余额越高 → 保底阈值越低，触发后必中保底奖品 |
| **风控限流** | 滑动窗口 1s/5 次 → 超限加入黑名单冷却池 |
| **返利兑换** | 精选商品卡片 → 选择 → 提交审核 → 24h 内到账 |
| **Kafka 异步** | 签到/抽奖/返利事件通过 Kafka 解耦，积分域异步消费 |
| **Redis 缓存** | 积分余额/保底计数/黑名单/奖品库存/限流全部 Redis 承载 |
| **降级兜底** | Redis 熔断 → 降级 DB 直扣；Kafka 不可用 → 本地事务表暂存 |

---

## 技术栈

| 层级 | 技术 | 用途 |
|------|------|------|
| **框架** | Spring Boot 3.2.5 | 应用核心 |
| **语言** | Java 17 | 开发语言 |
| **数据库** | MySQL 8.0 | 持久化存储（14 张表） |
| **缓存** | Redis 7 (Lettuce) | 积分余额、保底计数、黑名单、限流 |
| **消息队列** | Kafka 7.7 (Confluent) | 事件驱动、异步解耦 |
| **ORM** | MyBatis 3.0 | 数据访问 |
| **监控** | Prometheus + Grafana | 业务埋点、可视化面板 |
| **部署** | Docker Compose | 7 容器一键编排 |
| **前端** | 纯 HTML/CSS/JS (XHR) | 深海军蓝主题 SPA |

### 第三方依赖

- `micrometer-registry-prometheus` — Prometheus 指标暴露
- `spring-kafka` — Kafka 集成（acks=all + 幂等生产者）
- `spring-boot-starter-data-redis` — Redis 缓存
- `spring-boot-starter-actuator` — 健康检查、指标端点
- `mysql-connector-j` — MySQL 驱动
- `HikariCP` — 数据库连接池

---

## 架构总览

### 限界上下文（DDD Bounded Context）

```
┌─────────────────────────────────────────────────────┐
│                    抽奖返利平台                        │
│                                                       │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐ │
│  │  用户域  │  │  签到域  │  │  积分域  │  │  抽奖域  │ │
│  │  User   │  │  SignIn │  │ Account │  │ Lottery │ │
│  └─────────┘  └─────────┘  └─────────┘  └─────────┘ │
│                                                       │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐ │
│  │  奖品域  │  │  风控域  │  │  返利域  │  │  活动域  │ │
│  │  Prize  │  │RiskCtrl │  │  Rebate │  │Activity │ │
│  └─────────┘  └─────────┘  └─────────┘  └─────────┘ │
└─────────────────────────────────────────────────────┘
```

### 模块结构（Maven 多模块）

```
lottery-rebate-platform/
├── lottery-api              # REST API 层（6 个 Controller）
├── lottery-application      # 应用服务层（业务编排）
├── lottery-domain           # 领域层（8 个限界上下文）
├── lottery-infrastructure   # 基础设施层（MyBatis/Redis/Kafka）
├── lottery-common           # 公共工具（异常/常量/Result）
└── lottery-bootstrap        # 启动入口 + 配置
```

### 抽奖链路（目标 <100ms）

```
请求到达
  → 1. 风控检查 (Redis, ~1ms)
  → 2. 积分预扣 (Redis+Lua, ~5ms)
  → 3. 保底计算 (内存, ~1ms)
  → 4. Alias O(1) 概率抽奖 (内存, ~1ms)
  → 5. 结果落地 + Kafka 事件 (~5ms)
  ─────────────────────
  总计 ~13ms (留足余量)
```

---

## 快速开始

### 前置条件

- **Docker** 24+（含 Compose V2）
- **Git**
- 浏览器访问前端

### 一键部署

```bash
# 1. 克隆
git clone <repo-url>
cd lottery-rebate-platform

# 2. 构建 + 启动（全部自动化）
./scripts/start-local.sh

# 3. 浏览器打开
open http://localhost:8080
```

### 分步部署

```bash
# 1. 项目编译
mvn clean package -DskipTests

# 2. 启动中间件
docker compose up -d mysql redis zookeeper kafka

# 3. 初始化 Kafka Topic
docker compose up -d kafka-init

# 4. 构建 + 启动应用
docker compose build app
docker compose up -d app

# 5. 启动监控（可选）
docker compose up -d prometheus grafana
```

### 初始化测试数据

```bash
docker compose exec -T mysql mysql -u root -proot lottery_rebate \
  < lottery-infrastructure/src/main/resources/test-data.sql
```

### 验证部署

```bash
# 健康检查
curl http://localhost:8080/actuator/health

# 注册用户
curl -X POST http://localhost:8080/api/v1/user \
  -H 'Content-Type: application/json' \
  -d '{"userId":"demo","nickname":"Demo用户"}'

# 签到
curl -X POST http://localhost:8080/api/v1/signin \
  -H 'Content-Type: application/json' \
  -d '{"userId":"demo"}'

# 抽奖
curl -X POST http://localhost:8080/api/v1/lottery/draw \
  -H 'Content-Type: application/json' \
  -d '{"userId":"demo","activityId":"ACT_TEST_001"}'

# 环境健康检查
./scripts/check-env.sh
```

---

## API 文档

### 用户 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/v1/user` | 注册用户 |
| GET | `/api/v1/user/{userId}` | 查询用户 |

### 签到 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/v1/signin` | 每日签到 |
| GET | `/api/v1/signin/status?userId=` | 查询签到状态 |

### 抽奖 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/v1/lottery/draw` | 抽奖（核心路径） |
| GET | `/api/v1/lottery/guarantee/status` | 查询保底进度 |

### 积分 API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/v1/account/balance?userId=` | 查询积分余额 |
| GET | `/api/v1/account/transactions?userId=` | 查询积分流水 |

### 返利 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/v1/rebate/apply` | 申请返利兑换 |
| POST | `/api/v1/rebate/audit` | 审核返利（管理后台） |
| GET | `/api/v1/rebate/order/{orderId}` | 查询返利订单 |

### 活动管理 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/v1/admin/activity` | 创建活动 |
| POST | `/api/v1/admin/activity/{id}/start` | 启动活动 |
| POST | `/api/v1/admin/activity/{id}/rules` | 添加规则 |
| POST | `/api/v1/admin/activity/{id}/reload` | 热更新活动池 |

---

## 项目结构

```
lottery-rebate-platform/
├── pom.xml                           # 父 POM
├── docker-compose.yml                # 7 容器编排
├── Dockerfile                        # 多阶段构建
├── README.md                         # ← 本文档
├── DEPLOY.md                         # 生产部署手册
├── PERFORMANCE_REPORT.md             # 压测报告
│
├── lottery-api/src/main/java/.../controller/
│   ├── SignInController.java
│   ├── LotteryController.java
│   ├── RebateController.java
│   ├── AccountController.java
│   ├── UserController.java
│   └── ActivityAdminController.java
│
├── lottery-domain/src/main/java/.../domain/
│   ├── user/       — 用户聚合
│   ├── account/    — 积分账户 + 流水
│   ├── signin/     — 签到记录
│   ├── lottery/    — 抽奖 + 保底 + 概率引擎 ⭐
│   ├── prize/      — 奖品 + 奖品池 + 解锁规则
│   ├── riskcontrol/— 黑名单 + 限流
│   ├── rebate/     — 返利订单 + 审核
│   └── activity/   — 活动 + 规则
│
├── lottery-infrastructure/
│   ├── persistence/      — MyBatis Mapper + DO + Repository
│   ├── cache/            — RedisCacheService
│   ├── messaging/        — Kafka Event + Producer + Consumer
│   ├── config/           — ActivityPoolConfigLoader
│   └── monitor/          — DrawMetrics (Prometheus)
│
├── lottery-application/
│   ├── service/          — SignInApplicationService
│   │                     — ActivityApplicationService
│   └── coordinator/      — DrawCoordinator (抽奖编排)
│                         — RebateAuditCoordinator (返利审核)
│
├── lottery-bootstrap/
│   ├── src/main/java/.../LotteryApplication.java
│   └── src/main/resources/application.yml
│
├── frontend/
│   └── index.html        — SPA (深海军蓝主题)
│
├── scripts/
│   ├── start-local.sh    — 一键部署
│   ├── rebuild.sh        — 快速重部署
│   ├── check-env.sh      — 环境健康检查
│   ├── benchmark-lite.py — 轻量压测
│   └── serve_frontend.py — 前端预览代理
│
├── prometheus/
│   └── prometheus.yml    — Prometheus 配置
│
└── grafana/
    ├── datasources/      — 预配 Prometheus 数据源
    └── dashboards/       — 预配业务面板
```

---

## 更多文档

| 文档 | 说明 |
|------|------|
| [`DEPLOY.md`](./DEPLOY.md) | 生产部署手册（环境要求/配置/启停/备份/FAQ） |
| [`PERFORMANCE_REPORT.md`](./PERFORMANCE_REPORT.md) | 性能压测报告（3 场景阶梯压测/瓶颈分析） |
| [`lottery-rebate-architecture.md`](../lottery-rebate-architecture.md) | DDD 架构设计（8 限界上下文/协作/接口） |
| [`TASK.md`](../TASK.md) | 开发任务列表（9 Phase 进度追踪） |

---

## 开发团队

- **架构设计 & 全栈开发**: OpenClaw AI Agent
- **需求 & 产品**: 刘昭均
- **构建日期**: 2026-05-19
- **提交次数**: 16+ Git commits
- **代码统计**: 2,000+ 行 Java | 850+ 行前端 | 120+ 行配置文件

---

<p align="center">✦ LuckyDraw · 签到·抽奖·返利 ✦</p>