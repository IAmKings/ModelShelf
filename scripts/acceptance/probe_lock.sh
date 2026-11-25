#!/usr/bin/env bash
# T1 平台能力探针：在真机上验证「跨签名双 App 各自持久持有同一 SAF 目录」与
# 「FUSE 共享目录上 FileLock 的四种语义」。
#
# 判据（全部满足才算通过）：
#   1. 两个不同签名的 App 都拿到同一 tree URI 的持久读写授权，且 force-stop 后仍在。
#   2. 共享锁可被两个进程同时持有（isShared=true）。
#   3. 某进程持共享锁时，另一进程的独占锁必须失败。
#   4. 某进程持独占锁时，另一进程的独占锁必须失败。
#   5. 持锁进程被 force-stop 后，另一进程能立刻拿到独占锁（早于自然释放时间）。
#
# 输出：logcat 片段写入 docs/acceptance/evidence/T1/probe-logcat.txt
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
UI="$ROOT/scripts/acceptance/ui.py"
OUT="$ROOT/docs/acceptance/evidence/T1/probe-logcat.txt"
SERIAL="${ANDROID_SERIAL:-6D8H6TXSDYXC85PZ}"
ALPHA="com.modelshelf.fixture.alpha"
BETA="com.modelshelf.fixture.beta"
PROBE="com.modelshelf.testing.ProbeActivity"

mkdir -p "$(dirname "$OUT")"

log() { printf '\n=== %s ===\n' "$*"; }

open_app() {
  adb -s "$SERIAL" shell am start -n "$1/$PROBE" >/dev/null 2>&1 || true
  sleep 1
}

tap() { python3 "$UI" --serial "$SERIAL" tap "$1"; }

log "0. 清空日志并确认两 App 均已持有授权"
adb -s "$SERIAL" logcat -c
open_app "$BETA"
tap "2. 查看当前授权与目录内容" || true
sleep 1
open_app "$ALPHA"
tap "2. 查看当前授权与目录内容" || true
sleep 1

log "1. 共享锁并发：beta 持共享 15s，alpha 同时取共享（应成功）、再取独占（应失败）"
open_app "$BETA"
tap "5b. 共享锁：持锁 15 秒"
sleep 1
open_app "$ALPHA"
tap "5. 共享锁：立即尝试"
sleep 1
tap "3. 独占锁：立即尝试"
sleep 3

log "2. 等 beta 共享锁自然释放"
sleep 12

log "3. 独占锁互斥：beta 持独占 20s，alpha 取独占（应失败）"
open_app "$BETA"
tap "4. 独占锁：持锁 20 秒"
sleep 2
open_app "$ALPHA"
tap "3. 独占锁：立即尝试"
sleep 2

log "4. 杀持锁进程：force-stop beta 后，alpha 应立即拿到独占锁"
adb -s "$SERIAL" shell am force-stop "$BETA"
sleep 1
open_app "$ALPHA"
tap "3. 独占锁：立即尝试"
sleep 2

adb -s "$SERIAL" logcat -d -s PROBE:I > "$OUT"
echo
echo "证据已写入：$OUT"
cat "$OUT"
