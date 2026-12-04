#!/usr/bin/env python3
"""设备 UI 轻量驱动：按文本定位并点击，避免硬编码坐标在布局变化后误触。

用法：
    python3 scripts/acceptance/ui.py wait "夹具 A"        # 等文本出现（最多 15s）
    python3 scripts/acceptance/ui.py tap "4. 独占锁"      # 点击包含该子串的元素
    python3 scripts/acceptance/ui.py text                 # 列出当前所有可见文本
    python3 scripts/acceptance/ui.py shot /tmp/x.png      # 截图到本地
    python3 scripts/acceptance/ui.py logcat PROBE 20      # 取最近日志

所有命令都接受 --serial 指定设备；默认取 $ANDROID_SERIAL 或唯一在线设备。
"""
from __future__ import annotations

import argparse
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

DEFAULT_SERIAL = os.environ.get("ANDROID_SERIAL", "")


def serial() -> list[str]:
    s = DEFAULT_SERIAL
    if not s:
        out = subprocess.run(["adb", "devices"], capture_output=True, text=True).stdout
        devs = [line.split("\t")[0] for line in out.splitlines()[1:] if "\tdevice" in line]
        if len(devs) != 1:
            sys.exit(f"需要恰好一台在线设备，当前：{devs}")
        s = devs[0]
    return ["adb", "-s", s]


def sh(*args: str, timeout: int = 60) -> str:
    return subprocess.run(serial() + list(args), capture_output=True, text=True, timeout=timeout).stdout


def dump_tree(timeout: int = 30) -> ET.Element:
    sh("shell", "uiautomator", "dump", "/sdcard/ui.xml", timeout=timeout)
    xml = sh("shell", "cat", "/sdcard/ui.xml")
    if not xml.strip().startswith("<?xml"):
        start = xml.find("<?xml")
        if start < 0:
            sys.exit("uiautomator dump 失败：" + xml[:200])
        xml = xml[start:]
    return ET.fromstring(xml)


def center(bounds: str) -> tuple[int, int]:
    m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
    if not m:
        raise ValueError(bounds)
    x1, y1, x2, y2 = map(int, m.groups())
    return (x1 + x2) // 2, (y1 + y2) // 2


def find(node: ET.Element, needle: str) -> ET.Element | None:
    """优先精确匹配，退而求其次才做子串匹配。

    系统弹窗里常有「要允许…访问…吗？」这类包含按钮文案的长标题，纯子串匹配会点到标题
    而不是按钮，因此精确文本必须优先。
    """
    fallback: ET.Element | None = None
    for el in node.iter("node"):
        text = (el.get("text") or "").strip()
        if text == needle:
            return el
        if fallback is None and needle in text:
            fallback = el
    return fallback


def find_exact(node: ET.Element, needle: str) -> ET.Element | None:
    for el in node.iter("node"):
        if (el.get("text") or "").strip() == needle:
            return el
    return None


def find_contains(node: ET.Element, needle: str) -> ET.Element | None:
    for el in node.iter("node"):
        if needle in (el.get("text") or ""):
            return el
    return None


def cmd_text(_args) -> None:
    root = dump_tree()
    for el in root.iter("node"):
        t = (el.get("text") or "").strip()
        if t:
            print(f"{t[:60]}\t{el.get('bounds')}")


def screen_size() -> tuple[int, int]:
    out = sh("shell", "wm", "size")
    m = re.search(r"(\d+)x(\d+)", out)
    return (int(m.group(1)), int(m.group(2))) if m else (1080, 2400)


def swipe(direction: str, width: int, height: int) -> None:
    x = width // 2
    if direction == "up":
        sh("shell", "input", "swipe", str(x), str(int(height * 0.75)), str(x), str(int(height * 0.35)), "260")
    else:
        sh("shell", "input", "swipe", str(x), str(int(height * 0.35)), str(x), str(int(height * 0.75)), "260")
    time.sleep(0.4)


def cmd_tap(args) -> None:
    """点击包含目标文本的元素；元素在屏幕外时先滚动再点。

    Compose 的滚动列表会把屏幕外的节点也放进语义树，直接按它的坐标点会点在屏幕边缘甚至
    另一行按钮上，所以坐标必须落在可见区域内才动手。
    """
    deadline = time.time() + args.timeout
    width, height = screen_size()
    # 先回顶部，再只向下找：页面里的按钮顺序是稳定的，单向扫描比来回翻可靠。
    swipe("down", width, height)
    swipe("down", width, height)
    misses = 0
    exact_rounds = 0
    while time.time() < deadline:
        root = dump_tree()
        el = find_exact(root, args.needle)
        if el is None:
            # 短文案（「取消」「暂停」）极易被子串误命中更长的按钮（「取消下载」），
            # 因此先给精确匹配几次滚动机会，实在找不到才退回子串。
            exact_rounds += 1
            if exact_rounds > 6:
                el = find_contains(root, args.needle)
        if el is None:
            # Compose 的 LazyColumn 只组合可见项：找不到时向下翻，直到组合出来。
            misses += 1
            # 目标可能在当前视口的上方也可能在下方：两个方向都要找，
            # 只往下翻会让「先删包、再回上边点下载」这类流程永远等不到按钮。
            swipe("up", width, height)
            time.sleep(0.5)
            continue
        if el is not None:
            x, y = center(el.get("bounds", ""))
            if y > height - 60:
                swipe("up", width, height)
                continue
            if y < 60:
                swipe("down", width, height)
                continue
            sh("shell", "input", "tap", str(x), str(y))
            print(f"已点击：{el.get('text')[:40]} @({x},{y})")
            return
        time.sleep(0.5)
    sys.exit(f"等不到可点击文本：{args.needle}")


def cmd_wait(args) -> None:
    deadline = time.time() + args.timeout
    while time.time() < deadline:
        root = dump_tree()
        if find(root, args.needle) is not None:
            print("已出现：", args.needle)
            return
        time.sleep(0.5)
    sys.exit(f"超时未见文本：{args.needle}")


def cmd_shot(args) -> None:
    data = subprocess.run(serial() + ["exec-out", "screencap", "-p"], capture_output=True).stdout
    with open(args.path, "wb") as f:
        f.write(data)
    print("已保存：", args.path)


def cmd_logcat(args) -> None:
    out = subprocess.run(serial() + ["logcat", "-d", "-s", f"{args.tag}:I"], capture_output=True, text=True).stdout
    lines = [l for l in out.splitlines() if l.strip()][-args.lines:]
    print("\n".join(lines))


def main() -> None:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--serial", default="")
    sub = p.add_subparsers(dest="cmd", required=True)

    t = sub.add_parser("text", help="列出可见文本")
    t.set_defaults(func=cmd_text)

    tp = sub.add_parser("tap", help="按文本点击")
    tp.add_argument("needle")
    tp.add_argument("--timeout", type=float, default=15)
    tp.set_defaults(func=cmd_tap)

    w = sub.add_parser("wait", help="等待文本出现")
    w.add_argument("needle")
    w.add_argument("--timeout", type=float, default=15)
    w.set_defaults(func=cmd_wait)

    s = sub.add_parser("shot", help="截图")
    s.add_argument("path")
    s.set_defaults(func=cmd_shot)

    l = sub.add_parser("logcat", help="按 tag 取日志")
    l.add_argument("tag")
    l.add_argument("lines", nargs="?", type=int, default=20)
    l.set_defaults(func=cmd_logcat)

    args = p.parse_args()
    if args.serial:
        global DEFAULT_SERIAL
        DEFAULT_SERIAL = args.serial
    args.func(args)


if __name__ == "__main__":
    main()
