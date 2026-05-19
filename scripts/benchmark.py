#!/usr/bin/env python3
"""
抽奖返利平台 — 压测 v2
使用预创建用户 (ltuser_0001~0200)，每人 1000 积分
输出详细压测报告
"""
import asyncio, json, time, statistics, sys, os
try: import aiohttp
except:
    os.system("pip3 install aiohttp -q")
    import aiohttp

BASE_URL = "http://localhost:8080"
USERS = [f"ltuser_{i:04d}" for i in range(1, 201)]

# 阶梯配置: (标签, 并发数, 持续秒数)
DRAW_STEPS = [
    ("10并发", 10, 10), ("50并发", 50, 10), ("100并发", 100, 15),
    ("200并发", 200, 15), ("300并发", 300, 20),
]
SIGNIN_STEPS = [
    ("10并发", 10, 10), ("50并发", 50, 10), ("100并发", 100, 15),
]
MIXED_STEPS = [
    ("100并发", 100, 15), ("200并发", 200, 20),
]


class Benchmark:
    def __init__(self):
        self.results = []

    async def bench(self, session, sem, url, method="POST", json_data=None, uid_field="userId"):
        async with sem:
            start = time.time()
            try:
                if method == "POST":
                    async with session.post(url, json=json_data) as resp:
                        status = resp.status
                        await resp.read()
                else:
                    async with session.get(url) as resp:
                        status = resp.status
                        await resp.read()
                latency = (time.time() - start) * 1000
                return status, latency
            except Exception as e:
                return 0, (time.time() - start) * 1000

    async def run_step(self, name, concurrency, duration, url, method="POST", json_builder=None):
        print(f"\n{'─'*50}")
        print(f"  📊 {name}: 并发={concurrency}, 持续={duration}s")
        print(f"{'─'*50}")

        sem = asyncio.Semaphore(concurrency)
        connector = aiohttp.TCPConnector(limit=concurrency + 20, limit_per_host=concurrency + 20)
        timeout = aiohttp.ClientTimeout(total=30)

        async with aiohttp.ClientSession(connector=connector, timeout=timeout) as session:
            end_time = time.time() + duration
            tasks = []
            user_idx = 0

            while time.time() < end_time:
                uid = USERS[user_idx % len(USERS)]
                user_idx += 1
                if json_builder:
                    data = json_builder(uid)
                else:
                    data = None
                tasks.append(self.bench(session, sem, url, method, data))
                # 控制发请求速率
                if len(tasks) >= concurrency * 5:
                    await asyncio.sleep(0)

            # 收集结果
            statuses = []
            latencies = []
            if tasks:
                results = await asyncio.gather(*tasks)
                for status, lat in results:
                    statuses.append(status)
                    latencies.append(lat)

            n = len(latencies)
            if n == 0:
                print("  ⚠️ 无有效请求")
                return

            elapsed = duration
            qps = n / elapsed
            lat_sorted = sorted(latencies)
            p50 = lat_sorted[int(n * 0.50)]
            p90 = lat_sorted[int(n * 0.90)]
            p95 = lat_sorted[int(n * 0.95)]
            p99 = lat_sorted[int(n * 0.99)]
            avg = statistics.mean(latencies)
            max_lat = max(latencies)
            ok = sum(1 for s in statuses if s == 200)
            err = n - ok
            err_rate = err / n * 100

            print(f"  📈 结果:")
            print(f"     ├─ 总请求: {n}")
            print(f"     ├─ QPS:    {qps:.0f}")
            print(f"     ├─ 成功:   {ok}  | 失败: {err} ({err_rate:.1f}%)")
            print(f"     ├─ 平均:   {avg:.1f}ms")
            print(f"     ├─ P50:    {p50:.1f}ms")
            print(f"     ├─ P90:    {p90:.1f}ms")
            print(f"     ├─ P95:    {p95:.1f}ms")
            print(f"     ├─ P99:    {p99:.1f}ms")
            print(f"     └─ 最大:   {max_lat:.1f}ms")

            self.results.append({
                "name": name, "concurrency": concurrency, "duration": duration,
                "total": n, "qps": qps, "ok": ok, "err": err,
                "avg": avg, "p50": p50, "p90": p90, "p95": p95, "p99": p99, "max": max_lat
            })

    def print_report(self, title):
        print(f"\n{'='*75}")
        print(f"  📋 {title}")
        print(f"{'='*75}")
        print(f"  {'场景':>12} | {'并发':>6} | {'QPS':>8} | {'P50':>8} | {'P90':>8} | {'P99':>8} | {'最大':>8} | {'失败率':>8}")
        print(f"  {'-'*12}-+-{'-'*6}-+-{'-'*8}-+-{'-'*8}-+-{'-'*8}-+-{'-'*8}-+-{'-'*8}-+-{'-'*8}")
        for r in self.results:
            print(f"  {r['name']:>12} | {r['concurrency']:>6} | {r['qps']:>8.0f} | "
                  f"{r['p50']:>8.1f} | {r['p90']:>8.1f} | {r['p99']:>8.1f} | "
                  f"{r['max']:>8.1f} | {r['err']/r['total']*100:>7.1f}%")


async def run_draw(b):
    print(f"\n{'#'*60}")
    print(f"  # 🎰 场景1: 抽奖链路压测 (POST /lottery/draw)")
    print(f"{'#'*60}")
    for name, concurrency, duration in DRAW_STEPS:
        await b.run_step(name, concurrency, duration,
                         f"{BASE_URL}/api/v1/lottery/draw", "POST",
                         lambda uid: {"userId": uid, "activityId": "ACT_TEST_001"})


async def run_signin(b):
    print(f"\n{'#'*60}")
    print(f"  # 📅 场景2: 签到压测 (POST /signin)")
    print(f"{'#'*60}")
    for name, concurrency, duration in SIGNIN_STEPS:
        await b.run_step(name, concurrency, duration,
                         f"{BASE_URL}/api/v1/signin", "POST",
                         lambda uid: {"userId": uid})


async def run_mixed(b):
    print(f"\n{'#'*60}")
    print(f"  # 🔀 场景3: 混合压测 (7抽奖:2签到:1余额查询)")
    print(f"{'#'*60}")

    async def mixed_task(uid):
        # 按比例随机选择
        r = time.time() % 1.0
        if r < 0.7:
            return (f"{BASE_URL}/api/v1/lottery/draw", "POST",
                    {"userId": uid, "activityId": "ACT_TEST_001"})
        elif r < 0.9:
            return (f"{BASE_URL}/api/v1/signin", "POST", {"userId": uid})
        else:
            return (f"{BASE_URL}/api/v1/account/balance?userId={uid}", "GET", None)

    for name, concurrency, duration in MIXED_STEPS:
        sem = asyncio.Semaphore(concurrency)
        connector = aiohttp.TCPConnector(limit=concurrency + 20, limit_per_host=concurrency + 20)
        timeout = aiohttp.ClientTimeout(total=30)

        async with aiohttp.ClientSession(connector=connector, timeout=timeout) as session:
            end_time = time.time() + duration
            tasks = []
            user_idx = 0
            while time.time() < end_time:
                uid = USERS[user_idx % len(USERS)]
                user_idx += 1
                url, method, data = await mixed_task(uid)
                async def _with_sem(url=url, method=method, data=data, uid=uid):
                    async with sem:
                        s = time.time()
                        try:
                            if method == "POST":
                                async with session.post(url, json=data) as resp:
                                    st = resp.status; await resp.read()
                            else:
                                async with session.get(url) as resp:
                                    st = resp.status; await resp.read()
                            return st, (time.time() - s) * 1000
                        except:
                            return 0, (time.time() - s) * 1000
                tasks.append(_with_sem())
                if len(tasks) >= concurrency * 3:
                    await asyncio.sleep(0)

            statuses = []
            latencies = []
            if tasks:
                results = await asyncio.gather(*tasks)
                for status, lat in results:
                    statuses.append(status)
                    latencies.append(lat)

            n = len(latencies)
            if n == 0: continue
            qps = n / duration
            lat_sorted = sorted(latencies)
            p50 = lat_sorted[int(n * 0.50)]
            p90 = lat_sorted[int(n * 0.90)]
            p99 = lat_sorted[int(n * 0.99)]
            avg = statistics.mean(latencies)
            max_lat = max(latencies)
            err = sum(1 for s in statuses if s != 200)
            print(f"\n  📊 {name}: 总请求={n}, QPS={qps:.0f}, "
                  f"P50={p50:.1f}ms, P90={p90:.1f}ms, P99={p99:.1f}ms, "
                  f"最大={max_lat:.1f}ms, 失败率={err/n*100:.1f}%")
            b.results.append({
                "name": f"{name}(混合)", "concurrency": concurrency,
                "duration": duration, "total": n, "qps": qps,
                "ok": n-err, "err": err,
                "avg": avg, "p50": p50, "p90": p90, "p95": 0,
                "p99": p99, "max": max_lat
            })


async def main():
    b = Benchmark()
    print(f"{'='*60}")
    print(f"  抽奖返利平台 — 性能压测报告")
    print(f"  时间: {time.strftime('%Y-%m-%d %H:%M:%S')}")
    print(f"  目标: {BASE_URL}")
    print(f"  用户池: {len(USERS)} 人, 每人 1000 积分")
    print(f"{'='*60}")

    await run_draw(b)
    b.print_report("抽奖链路压测报告")

    await run_signin(b)
    b.print_report("签到压测报告")

    # await run_mixed(b)
    # b.print_report("混合场景压测报告")


if __name__ == "__main__":
    asyncio.run(main())