#!/usr/bin/env python3
"""
抽奖返利平台 — 性能压测脚本

模拟阶梯并发用户数，输出 P50/P90/P99 延迟、QPS、错误率。
使用 aiohttp 异步 HTTP 客户端实现高性能压测。

用法:
    python3 scripts/loadtest.py                    # 完整压测
    python3 scripts/loadtest.py --mode signin      # 仅签到
    python3 scripts/loadtest.py --mode draw        # 仅抽奖
    python3 scripts/loadtest.py --mode mixed       # 混合场景
"""
import asyncio
import json
import sys
import time
import statistics
import argparse
import os
from collections import defaultdict

try:
    import aiohttp
except ImportError:
    os.system("pip3 install aiohttp -q")
    import aiohttp

BASE_URL = "http://localhost:8080"
TEST_USER_PREFIX = "ltuser"
ACTIVITY_ID = "ACT_TEST_001"

# 阶梯压测配置
STAIR_STEPS = [
    ("10并发", 10, 15),
    ("50并发", 50, 15),
    ("100并发", 100, 15),
    ("200并发", 200, 20),
    ("500并发", 500, 20),
    ("1000并发", 1000, 30),
]

# 混合场景比例
MIX_RATIO = {"draw": 0.7, "signin": 0.2, "balance": 0.1}


class LoadTester:
    def __init__(self):
        self.results = defaultdict(list)
        self.errors = defaultdict(int)
        self.total_requests = 0

    async def health_check(self, session):
        async with session.get(f"{BASE_URL}/actuator/health") as resp:
            return resp.status

    async def register_user(self, session, user_id):
        data = {"userId": user_id, "nickname": f"user_{user_id}", "phone": f"138{user_id[:8].zfill(8)}"}
        async with session.post(f"{BASE_URL}/api/v1/user", json=data) as resp:
            return resp.status

    async def sign_in(self, session, user_id):
        data = {"userId": user_id}
        async with session.post(f"{BASE_URL}/api/v1/signin", json=data) as resp:
            return resp.status

    async def draw(self, session, user_id):
        data = {"userId": user_id, "activityId": ACTIVITY_ID}
        async with session.post(f"{BASE_URL}/api/v1/lottery/draw", json=data) as resp:
            body = await resp.text()
            return resp.status

    async def get_balance(self, session, user_id):
        async with session.get(f"{BASE_URL}/api/v1/account/balance?userId={user_id}") as resp:
            return resp.status

    async def run_user(self, session, user_id, mode="draw", duration=15):
        """单个用户在 duraton 秒内持续发请求"""
        end_time = time.time() + duration
        while time.time() < end_time:
            start = time.time()
            try:
                if mode == "health":
                    status = await self.health_check(session)
                elif mode == "signin":
                    status = await self.sign_in(session, user_id)
                elif mode == "draw":
                    status = await self.draw(session, user_id)
                elif mode == "balance":
                    status = await self.get_balance(session, user_id)
                elif mode == "mixed":
                    # 按比例随机选择
                    r = asyncio.get_event_loop().time() % 1.0
                    if r < MIX_RATIO["draw"]:
                        status = await self.draw(session, user_id)
                    elif r < MIX_RATIO["draw"] + MIX_RATIO["signin"]:
                        status = await self.sign_in(session, user_id)
                    else:
                        status = await self.get_balance(session, user_id)
                else:
                    status = await self.draw(session, user_id)

                latency = (time.time() - start) * 1000  # ms
                self.results[mode].append(latency)
                if status != 200:
                    self.errors[f"{mode}_{status}"] += 1

            except Exception as e:
                self.errors[f"{mode}_exception"] += 1
                latency = (time.time() - start) * 1000

            self.total_requests += 1

    async def warmup(self, concurrency=5, duration=5):
        """预热 — 注册一批测试用户"""
        print(f"  🔥 预热: 注册 {concurrency} 个测试用户...")
        users = [f"{TEST_USER_PREFIX}_warmup_{i}" for i in range(concurrency)]
        async with aiohttp.ClientSession() as session:
            tasks = [self.register_user(session, uid) for uid in users]
            await asyncio.gather(*tasks)
        print(f"  ✅ 预热完成")

    async def prepare_users(self, count):
        """准备测试用户并充值积分"""
        print(f"  📝 准备 {count} 个测试用户...")
        batch_size = 50
        users = [f"{TEST_USER_PREFIX}_{i}" for i in range(count)]
        async with aiohttp.ClientSession() as session:
            for i in range(0, len(users), batch_size):
                batch = users[i:i+batch_size]
                tasks = [self.register_user(session, uid) for uid in batch]
                statuses = await asyncio.gather(*tasks)
                success = sum(1 for s in statuses if s == 200)
                if i % 200 == 0:
                    print(f"    ...{i}/{count} 用户已注册 ({success} OK)")
        print(f"  ✅ {count} 用户就绪")
        return users

    async def run_stair_step(self, mode, concurrency, duration, label):
        """运行单阶梯压测"""
        print(f"\n  📊 [{label}] 并发={concurrency}, 持续={duration}s")
        self.results[mode] = []
        self.errors.clear()

        # 为每个并发用户分配不同的 user_id
        users = [f"{TEST_USER_PREFIX}_{mode}_{i}_{int(time.time())}" for i in range(concurrency)]

        connector = aiohttp.TCPConnector(limit=concurrency + 10, limit_per_host=concurrency + 10)
        timeout = aiohttp.ClientTimeout(total=30)

        async with aiohttp.ClientSession(connector=connector, timeout=timeout) as session:
            tasks = [self.run_user(session, users[i % len(users)], mode, duration)
                     for i in range(concurrency)]
            await asyncio.gather(*tasks)

        # 统计
        latencies = sorted(self.results[mode])
        if not latencies:
            print(f"  ⚠️  无有效请求")
            return

        n = len(latencies)
        elapsed = duration
        qps = n / elapsed if elapsed > 0 else 0
        p50 = latencies[int(n * 0.50)] if n > 10 else 0
        p90 = latencies[int(n * 0.90)] if n > 10 else 0
        p95 = latencies[int(n * 0.95)] if n > 10 else 0
        p99 = latencies[int(n * 0.99)] if n > 10 else 0
        avg = statistics.mean(latencies) if latencies else 0
        max_lat = max(latencies) if latencies else 0
        total_errors = sum(self.errors.values())
        error_rate = total_errors / n * 100 if n > 0 else 0

        print(f"  📈 结果:")
        print(f"     ├─ 总请求: {n}")
        print(f"     ├─ QPS: {qps:.1f}")
        print(f"     ├─ 平均延迟: {avg:.1f}ms")
        print(f"     ├─ P50: {p50:.1f}ms | P90: {p90:.1f}ms | P95: {p95:.1f}ms | P99: {p99:.1f}ms")
        print(f"     ├─ 最大延迟: {max_lat:.1f}ms")
        print(f"     ├─ 错误数: {total_errors}")
        print(f"     └─ 错误率: {error_rate:.2f}%")

        return {"qps": qps, "p50": p50, "p90": p90, "p99": p99, "avg": avg, "max": max_lat,
                "errors": total_errors, "error_rate": error_rate, "total": n, "concurrency": concurrency}

    async def run_scenario(self, mode, name):
        """完整压测场景"""
        print(f"\n{'='*60}")
        print(f"  🏋️  压测场景: {name}")
        print(f"{'='*60}")

        # 先准备用户（分配不同的用户给不同阶段避免被黑名单）
        await self.prepare_users(50)

        report = []
        for label, concurrency, duration in STAIR_STEPS:
            result = await self.run_stair_step(mode, concurrency, duration, label)
            if result:
                report.append(result)

        return report

    def print_report_summary(self, scenario, report):
        """打印报告摘要"""
        print(f"\n{'='*70}")
        print(f"  📋 压测报告: {scenario}")
        print(f"{'='*70}")
        print(f"  {'并发数':>8} | {'QPS':>8} | {'P50(ms)':>8} | {'P90(ms)':>8} | {'P99(ms)':>8} | {'最大(ms)':>8} | {'错误率':>8}")
        print(f"  {'-'*8}-+-{'-'*8}-+-{'-'*8}-+-{'-'*8}-+-{'-'*8}-+-{'-'*8}-+-{'-'*8}")
        for r in report:
            print(f"  {r['concurrency']:>8} | {r['qps']:>8.0f} | {r['p50']:>8.1f} | {r['p90']:>8.1f} | {r['p99']:>8.1f} | {r['max']:>8.1f} | {r['error_rate']:>7.2f}%")


async def main():
    parser = argparse.ArgumentParser(description="抽奖返利平台 — 压测工具")
    parser.add_argument("--mode", default="all", choices=["all", "health", "draw", "signin", "mixed"])
    args = parser.parse_args()

    tester = LoadTester()

    print(f"\n{'='*60}")
    print(f"  抽奖返利平台 — 性能压测")
    print(f"  目标: {BASE_URL}")
    print(f"  时间: {time.strftime('%Y-%m-%d %H:%M:%S')}")
    print(f"{'='*60}")

    # 预热
    # await tester.warmup()

    if args.mode in ("all", "health"):
        report = await tester.run_scenario("health", "健康检查 (GET /actuator/health)")
        tester.print_report_summary("健康检查", report)

    if args.mode in ("all", "draw"):
        report = await tester.run_scenario("draw", "抽奖核心链路 (POST /lottery/draw)")
        tester.print_report_summary("抽奖", report)

    if args.mode in ("all", "signin"):
        report = await tester.run_scenario("signin", "签到 (POST /signin)")
        tester.print_report_summary("签到", report)

    if args.mode in ("all", "mixed"):
        report = await tester.run_scenario("mixed", "混合场景 (7:2:1 抽奖:签到:查询)")
        tester.print_report_summary("混合场景", report)

    print(f"\n{'='*70}")
    print(f"  ✅ 压测完成")
    print(f"{'='*70}\n")


if __name__ == "__main__":
    asyncio.run(main())