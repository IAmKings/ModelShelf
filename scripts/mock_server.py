#!/usr/bin/env python3
"""验收用 HTTP 服务端：Range / If-Range / 强 ETag，外加可远程切换的故障模式。

为什么要自己写：A02/A09/A10 要验证「已就绪就不发请求」「四种服务端故障都不得拼出
READY 包」「断点续传真的从断点开始」，这需要按字节记账、并且能随时把 206 变成
200/坏 206/416。用 nginx 之类改不了这么多细节。

启动：
    python3 scripts/mock_server.py --models models --port 8080 \
        --log docs/acceptance/evidence/logs/server.jsonl

设备侧：
    adb reverse tcp:8080 tcp:8080
    # 之后设备访问 http://127.0.0.1:8080/models/... 即到本机

运行时切故障（不改端口、不重启，验收脚本用）：
    curl 'http://127.0.0.1:8080/__fault?mode=bad-206'
    curl 'http://127.0.0.1:8080/__fault?mode=none'

故障模式：
    none            正常
    ranged-200      忽略 Range，总是 200 全量（模拟不支持续传的 CDN）
    bad-206         回 206 但 Content-Range 起点故意写错（模拟坏掉的中继）
    range-416       任何带 Range 的请求都回 416
    hash-mismatch   回 206/200，但把第 64KiB 起的字节翻转一位
    drop-after-bytes=5242880  发满 N 字节后直接断开连接
    slow            每 64KiB 睡 200ms（用于人为制造「传输中杀进程」的窗口）
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import pathlib
import re
import sys
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlparse

RANGE_RE = re.compile(r"bytes=(\d+)-(\d*)")

STATE = {
    "fault": "none",
    "fault_arg": None,
    "log": None,
    "models": None,
    "rewrite": None,
    "auth_token": None,
    "lock": threading.Lock(),
}


def log_event(event: dict) -> None:
    event["ts"] = time.strftime("%Y-%m-%dT%H:%M:%S", time.localtime())
    with STATE["lock"]:
        if STATE["log"]:
            with open(STATE["log"], "a", encoding="utf-8") as handle:
                handle.write(json.dumps(event, ensure_ascii=False) + "\n")


def file_etag(path: pathlib.Path) -> str:
    """强 ETag：内容摘要前 32 位。断点续传时 If-Range 用它做验证。"""
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        while True:
            chunk = handle.read(1024 * 1024)
            if not chunk:
                break
            digest.update(chunk)
    return '"' + digest.hexdigest()[:32] + '"'


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def log_message(self, fmt: str, *args) -> None:  # 关掉默认 stderr 噪音
        pass

    # ------------------------------------------------------------------ 控制面
    def do_GET(self):
        parsed = urlparse(self.path)
        if parsed.path == "/__fault":
            query = parse_qs(parsed.query)
            mode = (query.get("mode") or ["none"])[0]
            STATE["fault"] = mode
            STATE["fault_arg"] = (query.get("arg") or [None])[0]
            log_event({"kind": "control", "mode": mode, "arg": STATE["fault_arg"]})
            self.respond_json({"fault": mode, "arg": STATE["fault_arg"]})
            return
        if parsed.path == "/__state":
            self.respond_json({"fault": STATE["fault"], "arg": STATE["fault_arg"]})
            return
        if parsed.path == "/__models":
            self.respond_json(self.model_index())
            return
        if parsed.path == "/__auth":
            query = parse_qs(parsed.query)
            token = (query.get("token") or [""])[0]
            STATE["auth_token"] = token or None
            log_event({"kind": "control", "auth": STATE["auth_token"]})
            self.respond_json({"auth": STATE["auth_token"]})
            return
        if parsed.path == "/__rewrite":
            query = parse_qs(parsed.query)
            mode = (query.get("mode") or ["off"])[0]
            directory = (query.get("dir") or ["smoke-tiny/1"])[0]
            STATE["rewrite"] = None if mode == "off" else {"dir": directory, "mode": mode}
            log_event({"kind": "control", "rewrite": STATE["rewrite"]})
            self.respond_json({"rewrite": STATE["rewrite"]})
            return
        self.serve(parsed.path)

    def do_HEAD(self):
        self.serve(urlparse(self.path).path, head_only=True)

    def respond_json(self, payload) -> None:
        body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)

    def model_index(self):
        index_path = STATE["models"] / "index.json"
        if not index_path.exists():
            return {}
        return json.loads(index_path.read_text())

    # ------------------------------------------------------------------ 数据面
    def serve(self, path: str, head_only: bool = False) -> None:
        mirror = False
        if path.startswith("/mirror/"):
            mirror = True
            path = path[len("/mirror"):]
        token = STATE.get("auth_token")
        if token and self.headers.get("Authorization") != f"Bearer {token}":
            log_event({"kind": "auth", "path": path, "status": 401})
            self.fail(401, "需要 Bearer token")
            return
        relative = path.lstrip("/")

        # 客户端按 /models/<dir>/... 取文件，而 --models 指向的就是 models 目录本身
        if relative.startswith("models/"):
            relative = relative[len("models/"):]
        target = (STATE["models"] / relative).resolve()
        try:
            target.relative_to(STATE["models"].resolve())
        except ValueError:
            self.fail(400, "路径越界")
            return
        rewrite = STATE.get("rewrite")
        if rewrite and relative == rewrite["dir"] + "/manifest.json" and target.is_file():
            manifest = json.loads(target.read_text())
            port = self.server.server_address[1]
            for item in manifest.get("files", []):
                if rewrite["mode"] == "absolute":
                    item["url"] = f'http://127.0.0.1:{port}/models/{rewrite["dir"]}/{item["path"]}'
                elif rewrite["mode"] == "bad":
                    item["url"] = "http://example.com/" + item["path"]
            body = json.dumps(manifest, ensure_ascii=False).encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.send_header("Cache-Control", "no-store")
            self.end_headers()
            if not head_only:
                self.wfile.write(body)
            return
        if not target.is_file():
            log_event({"kind": "404", "path": path})
            self.fail(404, "不存在")
            return

        total = target.stat().st_size
        etag = file_etag(target)
        range_header = self.headers.get("Range")
        if_range = self.headers.get("If-Range")
        fault = STATE["fault"]

        start = 0
        end = total - 1
        partial = False

        if range_header and fault != "ranged-200":
            if fault == "range-416":
                log_event({"kind": "fault", "fault": "range-416", "path": path, "range": range_header})
                self.send_response(416)
                self.send_header("Content-Range", f"bytes */{total}")
                self.send_header("Content-Length", "0")
                self.end_headers()
                return
            match = RANGE_RE.match(range_header.strip())
            if not match:
                self.fail(400, "Range 头无法解析")
                return
            start = int(match.group(1))
            if match.group(2):
                end = int(match.group(2))
            # If-Range 不匹配（内容已变）时按 RFC 7233 回整个实体
            if if_range and if_range.strip() != etag:
                log_event({"kind": "if-range-miss", "path": path, "if_range": if_range, "etag": etag})
                start, end, partial = 0, total - 1, False
            elif start >= total:
                self.send_response(416)
                self.send_header("Content-Range", f"bytes */{total}")
                self.send_header("Content-Length", "0")
                self.end_headers()
                return
            else:
                end = min(end, total - 1)
                partial = True

        content_length = end - start + 1
        if partial:
            self.send_response(206)
            content_range = f"bytes {start}-{end}/{total}"
            if fault == "bad-206":
                content_range = f"bytes {max(0, start - 4096)}-{end}/{total}"
            self.send_header("Content-Range", content_range)
        else:
            self.send_response(200)
        self.send_header("Content-Type", "application/octet-stream")
        self.send_header("Content-Length", str(content_length))
        self.send_header("Accept-Ranges", "bytes")
        self.send_header("ETag", etag)
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        if head_only:
            return

        sent = 0
        limit = None
        if fault.startswith("drop-after-bytes"):
            limit = int(STATE["fault_arg"] or fault.split("=")[-1] or 5 * 1024 * 1024)
        flip_at = 64 * 1024 if fault == "hash-mismatch" else None

        with target.open("rb") as handle:
            handle.seek(start)
            remaining = content_length
            while remaining > 0:
                chunk = handle.read(min(64 * 1024, remaining))
                if not chunk:
                    break
                if flip_at is not None and start + sent + len(chunk) > flip_at:
                    offset = flip_at - (start + sent)
                    if 0 <= offset < len(chunk):
                        mutated = bytearray(chunk)
                        mutated[offset] ^= 0xFF
                        chunk = bytes(mutated)
                        flip_at = None
                if limit is not None and sent + len(chunk) > limit:
                    chunk = chunk[: max(0, limit - sent)]
                try:
                    self.wfile.write(chunk)
                except (BrokenPipeError, ConnectionResetError):
                    break
                sent += len(chunk)
                remaining -= len(chunk)
                if limit is not None and sent >= limit:
                    log_event({"kind": "fault", "fault": "drop-after-bytes", "path": path, "sent": sent})
                    try:
                        self.wfile.flush()
                        self.connection.close()
                    except OSError:
                        pass
                    return
                if fault == "slow":
                    time.sleep(0.2)

        log_event(
            {
                "kind": "file",
                "path": path,
                "status": 206 if partial else 200,
                "range": range_header,
                "if_range": if_range,
                "start": start,
                "bytes": sent,
                "mirror": mirror,
            }
        )

    def fail(self, code: int, message: str) -> None:
        body = message.encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "text/plain; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--models", default="models")
    parser.add_argument("--port", type=int, default=8080)
    parser.add_argument("--bind", default="0.0.0.0")
    parser.add_argument("--log", default=None)
    parser.add_argument("--fault", default="none")
    args = parser.parse_args()

    models = pathlib.Path(args.models).resolve()
    if not models.is_dir():
        print(f"模型目录不存在：{models}（先跑 scripts/gen_models.py）", file=sys.stderr)
        return 2
    STATE["models"] = models
    STATE["fault"] = args.fault
    if args.log:
        pathlib.Path(args.log).parent.mkdir(parents=True, exist_ok=True)
        STATE["log"] = args.log

    server = ThreadingHTTPServer((args.bind, args.port), Handler)
    print(f"serving {models} on http://{args.bind}:{args.port}  fault={args.fault}")
    print(f"日志：{args.log or '（未写日志）'}")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\n已停止")
    finally:
        server.server_close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
