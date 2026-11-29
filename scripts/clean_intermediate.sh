#!/usr/bin/env bash
# 清掉可重建的中间产物，保留源码、发布产物与验收证据。
#
# 会删除：
#   - 各模块 build/ 与示例工程 build/（Gradle 可重建，约 3 GB）
#   - models/（合成模型与真实模型副本；scripts/gen_models.py + gen_real_models.py 几秒重建）
#   - 项目级 .gradle/ 与 samples/consumer/.gradle/
# 不会删除：dist/、docs/acceptance/evidence/、git 历史。
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

before="$(du -sh . 2>/dev/null | awk '{print $1}')"

rm -rf build */build */*/build samples/consumer/build samples/consumer/app/build
rm -rf .gradle samples/consumer/.gradle
rm -rf models

after="$(du -sh . 2>/dev/null | awk '{print $1}')"
echo "== 清理完成：${before} → ${after} =="
echo "重新生成测试模型：python3 scripts/gen_models.py && python3 scripts/gen_real_models.py"
