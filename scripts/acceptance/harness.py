#!/usr/bin/env python3
"""验收驱动公用件：把「设备上发生的事实」收成可复核的证据。

设计原则：
- 不模拟。每条判据都来自真机 logcat、mock 服务端的字节日志或设备上的文件系统；
- 每个用例自己写 `docs/acceptance/evidence/<case>/result.json`，附命令与原始日志摘录；
- 断言失败不吞异常：失败也会落到 result.json，验收人能看到是哪一条红。

    from harness import *
    slice = server_mark()
    launch(PKG_A); tap("下载小包"); wait_log("result=Ready")
    server_since(slice)
"""
from __future__ import annotations

import json
import os
import re
import subprocess
import sys
import time
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
EVIDENCE = ROOT / "docs/acceptance/evidence"
SERVER_LOG = EVIDENCE / "logs/server.jsonl"
SERVER_BASE = "http://127.0.0.1:8080"
REQUIRED = "6D8H6TXSDYXC85PZ"

PKG_MANAGER = "com.modelshelf.manager"
PKG_A = "com.modelshelf.fixture.alpha"
PKG_B = "com.modelshelf.fixture.beta"
PKG_G = "com.modelshelf.fixture.gamma"

APK_MANAGER = ROOT / "app-manager/build/outputs/apk/debug/app-manager-debug.apk"
APK_A = ROOT / "fixtures/alpha/build/outputs/apk/debug/alpha-debug.apk"
APK_G = ROOT / "fixtures/gamma/build/outputs/apk/debug/gamma-debug.apk"
APK_B = ROOT / "fixtures/beta/build/outputs/apk/debug/beta-debug.apk"

SHARED = "/storage/emulated/0/Documents/ModelLibrary"
DIGEST_EMBED = "ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c"
DIGEST_ASR = "98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2"
DIGEST_SMOKE = "21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c"
DIGEST_V2 = "6128ea05ffb5180d5c2eac718ccd226b43db8a4ab216de359935e57d0985eea6"


def sh(*args: str, timeout: int = 120) -> str:
    return subprocess.run(
        ["adb", "-s", os.environ.get("ANDROID_SERIAL", REQUIRED), *args],
        capture_output=True, text=True, timeout=timeout,
    ).stdout


def screenshot(case: str, name: str) -> str:
    """把当前屏幕存进证据目录；同名文件覆盖，便于复跑后看最新一张。"""
    target = EVIDENCE / case / f"{name}.png"
    target.parent.mkdir(parents=True, exist_ok=True)
    with open(target, "wb") as fh:
        subprocess.run(
            ["adb", "-s", os.environ.get("ANDROID_SERIAL", REQUIRED), "exec-out", "screencap", "-p"],
            stdout=fh, check=False,
        )
    return str(target)


def logcat_clear() -> None:
    sh("logcat", "-c")


def logcat(tag: str, lines: int = 400) -> str:
    out = sh("logcat", "-d", "-b", "main", "-t", "3000", "-s", f"{tag}:I")
    kept = [line for line in out.splitlines() if line.strip()]
    return "\n".join(kept[-lines:])


def launch(pkg: str) -> None:
    sh("shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1")


def stop(pkg: str) -> None:
    sh("shell", "am", "force-stop", pkg)


def install(apk: Path) -> str:
    return sh("install", "-r", str(apk), timeout=180).strip().splitlines()[-1] if sh else ""


def uninstall(pkg: str) -> str:
    return subprocess.run(
        ["adb", "-s", os.environ.get("ANDROID_SERIAL", REQUIRED), "uninstall", pkg],
        capture_output=True, text=True,
    ).stdout.strip()


def tap(text: str, timeout: float = 15) -> str:
    """按文本点击（精确优先，见 ui.py）；返回 ui.py 的输出，失败时便于写进证据。"""
    done = subprocess.run(
        [sys.executable, str(ROOT / "scripts/acceptance/ui.py"), "tap", text, "--timeout", str(timeout)],
        capture_output=True, text=True, check=False,
    )
    return (done.stdout + done.stderr).strip()


def wait_log(tag: str, needle: str, timeout: float = 90) -> str | None:
    """等 logcat 里出现某行；返回该行，超时返回 None。"""
    deadline = time.time() + timeout
    while time.time() < deadline:
        for line in logcat(tag).splitlines():
            if needle in line:
                return line.strip()
        time.sleep(0.7)
    return None


def mark_log(tag: str) -> str:
    """记录当前时刻，用于「只认此后新增的日志」（比行号稳，缓冲区滚动也不影响）。"""
    now = time.time()
    return time.strftime("%m-%d %H:%M:%S", time.localtime(now)) + ".%03d" % int((now % 1) * 1000)


def wait_new_log(tag: str, needle: str, mark: str, timeout: float = 90) -> str | None:
    """只匹配 mark 之后的新日志——避免命中上一步留下的同名字样。"""
    deadline = time.time() + timeout
    while time.time() < deadline:
        for line in logcat(tag, 4000).splitlines():
            if len(line) >= 18 and line[:18] >= mark and needle in line:
                return line.strip()
        time.sleep(0.7)
    return None


def wait_logs(tag: str, needles: list[str], timeout: float = 120) -> dict[str, str]:
    """等若干行全部出现，返回命中行；缺的键不出现在结果里。"""
    deadline = time.time() + timeout
    found: dict[str, str] = {}
    while time.time() < deadline and len(found) < len(needles):
        lines = logcat(tag).splitlines()
        for needle in needles:
            if needle in found:
                continue
            for line in lines:
                if needle in line:
                    found[needle] = line.strip()
                    break
        time.sleep(0.7)
    return found


def shell(cmd: str, timeout: int = 120) -> str:
    return sh("shell", cmd, timeout=timeout)


def file_size(path: str) -> int:
    out = shell(f"stat -c %s '{path}' 2>/dev/null").strip()
    return int(out) if out.isdigit() else -1


def path_exists(path: str) -> bool:
    return "No such file" not in shell(f"ls -d '{path}' 2>&1") and shell(f"ls -d '{path}' 2>&1").strip() != ""


def du(path: str) -> int:
    """目录占用（KiB 换算为字节，取 apparemt size 会偏小，这里用 du -sk）。"""
    out = shell(f"du -sk '{path}' 2>/dev/null").strip().split()
    return int(out[0]) * 1024 if out and out[0].isdigit() else -1


# ------------------------------------------------------------------ 服务端

def server_fault(mode: str, arg: str | None = None) -> dict:
    url = f"{SERVER_BASE}/__fault?mode={mode}"
    if arg is not None:
        url += f"&arg={arg}"
    with urllib.request.urlopen(url, timeout=5) as response:
        return json.loads(response.read())


def server_rewrite(mode: str = "off", directory: str = "smoke-tiny/1") -> dict:
    """让 mock 服务端改写指定 manifest 的 files[].url（issue #3 验收用）。"""
    url = f"{SERVER_BASE}/__rewrite?mode={mode}&dir={directory}"
    with urllib.request.urlopen(url, timeout=5) as response:
        return json.loads(response.read())


def server_auth(token: str = "") -> dict:
    """让 mock 要求（或关闭）Bearer 鉴权，A56 用。"""
    url = f"{SERVER_BASE}/__auth?token={token}"
    with urllib.request.urlopen(url, timeout=5) as response:
        return json.loads(response.read())


def server_state() -> dict:
    with urllib.request.urlopen(f"{SERVER_BASE}/__state", timeout=5) as response:
        return json.loads(response.read())


def server_mark() -> int:
    if not SERVER_LOG.exists():
        return 0
    with SERVER_LOG.open() as handle:
        return sum(1 for _ in handle)


def server_since(mark: int) -> list[dict]:
    if not SERVER_LOG.exists():
        return []
    with SERVER_LOG.open() as handle:
        lines = handle.readlines()[mark:]
    entries = []
    for line in lines:
        line = line.strip()
        if not line:
            continue
        try:
            entries.append(json.loads(line))
        except json.JSONDecodeError:
            continue
    return entries


def file_requests(entries: list[dict], path_needle: str) -> list[dict]:
    return [
        entry for entry in entries
        if entry.get("kind") == "file" and path_needle in entry.get("path", "")
    ]


def bytes_served(entries: list[dict]) -> int:
    return sum(entry.get("bytes", 0) for entry in entries if entry.get("kind") == "file")


# ------------------------------------------------------------------ 证据

class Case:
    def __init__(self, case_id: str, title: str) -> None:
        self.case_id = case_id
        self.title = title
        self.checks: list[dict] = []
        self.logs: dict[str, str] = {}
        self.started = time.strftime("%Y-%m-%dT%H:%M:%S%z")
        self.result: dict | None = None

    def check(self, name: str, ok: bool, detail: str = "") -> bool:
        self.checks.append({"name": name, "ok": bool(ok), "detail": detail})
        print(("  ✅ " if ok else "  ❌ ") + name + (f" — {detail}" if detail else ""))
        return bool(ok)

    def note(self, name: str, content: str) -> None:
        self.logs[name] = content

    def finish(self, notes: str = "") -> dict:
        directory = EVIDENCE / self.case_id
        directory.mkdir(parents=True, exist_ok=True)
        result = {
            "case": self.case_id,
            "title": self.title,
            "startedAt": self.started,
            "finishedAt": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
            "passed": all(check["ok"] for check in self.checks) and bool(self.checks),
            "checks": self.checks,
            "notes": notes,
            "logs": self.logs,
        }
        (directory / "result.json").write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n")
        with (directory / "README.md").open("a") as handle:
            handle.write(f"\n## {self.case_id} {self.title} · {'通过' if result['passed'] else '未通过'}\n\n")
            for check in self.checks:
                handle.write(f"- {'✅' if check['ok'] else '❌'} {check['name']}"
                             + (f" — {check['detail']}" if check["detail"] else "") + "\n")
            if notes:
                handle.write(f"\n{notes}\n")
        self.result = result
        print(f"\n{self.case_id} {'通过' if result['passed'] else '未通过'} → {directory}/result.json")
        return result
