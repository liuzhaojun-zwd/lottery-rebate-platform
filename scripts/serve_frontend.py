#!/usr/bin/env python3
"""
前端预览服务 — 静态文件 + API 反向代理
修复: 稳健的 log_message, 处理 favicon 404
"""
import http.server, urllib.request, urllib.error, os, sys, signal

FRONTEND_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "frontend")
BACKEND = os.environ.get("BACKEND", "http://localhost:8080")
PORT = int(os.environ.get("PORT", "3000"))


class ProxyHandler(http.server.SimpleHTTPRequestHandler):
    def do_GET(self):
        p = self.path
        if p.startswith("/api/") or p.startswith("/actuator/"):
            return self._proxy("GET")
        if p == "/favicon.ico":
            self.send_response(204); self.end_headers(); return
        return super().do_GET()

    def do_POST(self):
        if self.path.startswith("/api/") or self.path.startswith("/actuator/"):
            return self._proxy("POST")
        self.send_response(405); self.end_headers()

    def _proxy(self, method):
        url = BACKEND + self.path
        body = None
        cl = int(self.headers.get("Content-Length", 0))
        if cl > 0:
            body = self.rfile.read(cl)

        req = urllib.request.Request(url, data=body, method=method)
        if "Content-Type" in self.headers:
            req.add_header("Content-Type", self.headers["Content-Type"])

        try:
            resp = urllib.request.urlopen(req, timeout=10)
            self.send_response(resp.status)
            for k, v in resp.headers.items():
                lk = k.lower()
                if lk not in ("transfer-encoding", "content-encoding", "content-length", "connection"):
                    self.send_header(k, v)
            self.send_header("Access-Control-Allow-Origin", "*")
            self.end_headers()
            self.wfile.write(resp.read())
        except urllib.error.HTTPError as e:
            self.send_response(e.code)
            self.send_header("Content-Type", "application/json")
            self.send_header("Access-Control-Allow-Origin", "*")
            self.end_headers()
            d = e.read()
            if d:
                self.wfile.write(d)

    def log_message(self, fmt, *args):
        try:
            sys.stderr.write(f"  [{self.log_date_time_string()}] {' '.join(str(a) for a in args)}\n")
        except Exception:
            pass


def main():
    os.chdir(FRONTEND_DIR)
    server = http.server.HTTPServer(("0.0.0.0", PORT), ProxyHandler)

    print(f"\n  🎨 前端预览服务")
    print(f"  ───────────────────────────────")
    print(f"  地址: http://0.0.0.0:{PORT}")
    print(f"  API:  → {BACKEND}")
    print(f"  目录: {FRONTEND_DIR}")
    print(f"  ───────────────────────────────")
    print(f"  按 Ctrl+C 停止\n")

    signal.signal(signal.SIGINT, lambda s, f: sys.exit(0))
    signal.signal(signal.SIGTERM, lambda s, f: sys.exit(0))
    server.serve_forever()


if __name__ == "__main__":
    main()