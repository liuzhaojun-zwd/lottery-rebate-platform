#!/usr/bin/env python3
"""
前端预览服务 — 静态文件 + API 反向代理
"""
import http.server, urllib.request, urllib.error, os, sys, signal

FRONTEND_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "frontend")
BACKEND = os.environ.get("BACKEND", "http://localhost:8080")
PORT = int(os.environ.get("PORT", "3000"))


class ProxyHandler(http.server.SimpleHTTPRequestHandler):
    def do_GET(self):
        if self.path.startswith("/api/") or self.path.startswith("/actuator/"):
            return self._proxy("GET")
        return super().do_GET()

    def do_POST(self):
        if self.path.startswith("/api/") or self.path.startswith("/actuator/"):
            return self._proxy("POST")
        return super().do_POST()

    def _proxy(self, method):
        url = BACKEND + self.path
        body = None
        content_length = int(self.headers.get("Content-Length", 0))
        if content_length > 0:
            body = self.rfile.read(content_length)

        req = urllib.request.Request(url, data=body, method=method)
        for key in ("Content-Type",):
            if key in self.headers:
                req.add_header(key, self.headers[key])

        try:
            resp = urllib.request.urlopen(req, timeout=10)
            self.send_response(resp.status)
            for key, val in resp.headers.items():
                lk = key.lower()
                if lk not in ("transfer-encoding", "content-encoding", "content-length", "connection"):
                    self.send_header(key, val)
            self.send_header("Access-Control-Allow-Origin", "*")
            self.end_headers()
            self.wfile.write(resp.read())
        except urllib.error.HTTPError as e:
            self.send_response(e.code)
            self.send_header("Content-Type", "application/json")
            self.send_header("Access-Control-Allow-Origin", "*")
            self.end_headers()
            data = e.read()
            if data:
                self.wfile.write(data)

    def log_message(self, fmt, *args):
        sys.stderr.write(f"  [{self.log_date_time_string()}] {args[0]} {args[1]} {args[2]}\n")


def main():
    os.chdir(FRONTEND_DIR)
    server = http.server.HTTPServer(("0.0.0.0", PORT), ProxyHandler)

    print(f"  🎨 前端预览服务")
    print(f"  ─────────────────────────────")
    print(f"  地址: http://0.0.0.0:{PORT}")
    print(f"  API:  → {BACKEND}")
    print(f"  文件: {FRONTEND_DIR}/index.html")
    print(f"  ─────────────────────────────")
    print(f"  按 Ctrl+C 停止\n")

    def shutdown(sig, frame):
        print("\n  服务已停止")
        sys.exit(0)
    signal.signal(signal.SIGINT, shutdown)
    signal.signal(signal.SIGTERM, shutdown)

    server.serve_forever()


if __name__ == "__main__":
    main()