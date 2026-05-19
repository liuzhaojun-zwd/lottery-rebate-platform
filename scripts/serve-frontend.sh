#!/bin/bash
# 启动前端预览服务（Python代理服务器）
# 端口 3000 → 前端页面
# /api/* → 转发到后端 8080
set -e

cd "$(dirname "$0")/.."

PORT=${1:-3000}
BACKEND=${BACKEND:-http://localhost:8080}

echo "============================================"
echo "  🎨 前端预览服务"
echo "============================================"
echo ""
echo "  前端地址: http://localhost:$PORT"
echo "  API代理:  → $BACKEND"
echo ""
echo "  按 Ctrl+C 停止"
echo "============================================"
echo ""

python3 -c "
import http.server, urllib.request, os, sys

PORT = int(os.environ.get('PORT', '$PORT'))
BACKEND = os.environ.get('BACKEND', '$BACKEND')
FRONTEND_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'frontend')

class ProxyHandler(http.server.SimpleHTTPRequestHandler):
    def do_GET(self):
        if self.path.startswith('/api/') or self.path.startswith('/actuator/'):
            self.proxy('GET')
        else:
            super().do_GET()

    def do_POST(self):
        if self.path.startswith('/api/') or self.path.startswith('/actuator/'):
            self.proxy('POST')

    def proxy(self, method):
        url = BACKEND + self.path
        content_length = int(self.headers.get('Content-Length', 0))
        body = self.rfile.read(content_length) if content_length > 0 else None

        req = urllib.request.Request(url, data=body, method=method)
        req.add_header('Content-Type', 'application/json')

        try:
            resp = urllib.request.urlopen(req)
            self.send_response(resp.status)
            for key, val in resp.headers.items():
                if key.lower() not in ('transfer-encoding', 'content-encoding', 'content-length'):
                    self.send_header(key, val)
            self.send_header('Access-Control-Allow-Origin', '*')
            self.end_headers()
            self.wfile.write(resp.read())
        except urllib.error.HTTPError as e:
            self.send_response(e.code)
            self.send_header('Content-Type', 'application/json')
            self.send_header('Access-Control-Allow-Origin', '*')
            self.end_headers()
            self.wfile.write(e.read())

    def log_message(self, format, *args):
        sys.stderr.write(f'  [{self.log_date_time_string()}] {args[0]} {args[1]} {args[2]}\\n')

os.chdir(FRONTEND_DIR)
server = http.server.HTTPServer(('0.0.0.0', PORT), ProxyHandler)
print(f'  Server started on http://0.0.0.0:{PORT}')
server.serve_forever()
" 2>&1