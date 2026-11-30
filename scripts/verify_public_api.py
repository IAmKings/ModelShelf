#!/usr/bin/env python3
"""校验发布 AAR 的公开 API 没有「少」或「变」，只允许新增。

用法：
    python3 scripts/verify_public_api.py                 # 与冻结基线比对
    python3 scripts/verify_public_api.py --update        # 重新冻结（只应在确认新增是有意之后）
    python3 scripts/verify_public_api.py --aar path/to.aar
    python3 scripts/verify_public_api.py --core-jar path/to/core.jar

基线同时覆盖 `:sdk`（AAR 内 classes.jar）与 `:core`（独立 jar，随 Maven 坐标分发），
因为 ModelHandle、CacheResult 这类类型定义在 core，只查 AAR 会漏掉它们。

为什么用 javap 而不是抓源码：签名是发布物的真实形态，Kotlin 的默认参数、内部类、
`internal` 修饰都会在这里体现成字节码；源码扫描对 `@JvmOverloads`、类型别名、
`internal` 的误判太多，冻结基线就失去意义。

规则（PRD §6.2「只增不改」）：
- 基线里的每一行必须仍然存在且一模一样；少一行、改一行都算破坏兼容。
- 新增的行允许，但会打印出来让评审看见。
"""
from __future__ import annotations

import argparse
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASELINE = ROOT / "docs" / "api" / "public_api.txt"
DEFAULT_AAR = ROOT / "sdk" / "build" / "outputs" / "aar" / "sdk-release.aar"


def default_core_jar() -> Path:
    libs = sorted((ROOT / "core" / "build" / "libs").glob("core-*.jar"))
    concrete = [jar for jar in libs if not jar.name.endswith("-sources.jar")]
    # 不要按文件名排序：beta.10 会排在 beta.9 前面，可能拿到上一次构建的旧 jar
    if not concrete:
        return ROOT / "core" / "build" / "libs" / "core.jar"
    return max(concrete, key=lambda jar: jar.stat().st_mtime)

# 这些类不算契约面：R 文件、BuildConfig、内部实现包、合成类
SKIP_PATTERNS = (
    re.compile(r"/internal/"),
    re.compile(r"^com/modelshelf/sdk/R(\$|\.class)"),
    re.compile(r"^com/modelshelf/sdk/BuildConfig\.class"),
    re.compile(r"\$\$"),
)

# javap 输出里没有信息量的行
DROP_LINES = re.compile(r"^(Compiled from|Warning:|Classfile )")


def class_names(jar: Path) -> list[str]:
    names = []
    with zipfile.ZipFile(jar) as zf:
        for entry in sorted(zf.namelist()):
            if not entry.endswith(".class"):
                continue
            if any(p.search(entry) for p in SKIP_PATTERNS):
                continue
            names.append(entry[: -len(".class")].replace("/", "."))
    return names


def dump(jar: Path, classes: list[str]) -> list[str]:
    javap = shutil.which("javap")
    if javap is None:
        java_home = Path(
            subprocess.run(
                ["/usr/libexec/java_home", "-v", "21"], capture_output=True, text=True, check=False
            ).stdout.strip()
        )
        candidate = java_home / "bin" / "javap"
        if not candidate.exists():
            sys.exit("找不到 javap：请安装 JDK 21 或在 PATH 里提供 javap")
        javap = str(candidate)

    lines: list[str] = []
    for name in classes:
        out = subprocess.run(
            [javap, "-classpath", str(jar), "-public", name],
            capture_output=True,
            text=True,
            check=False,
        )
        if out.returncode != 0:
            sys.exit(f"javap 失败：{name}\n{out.stderr.strip()}")
        body = [line.strip() for line in out.stdout.splitlines()]
        body = [line for line in body if line and not DROP_LINES.match(line)]
        if not body:
            continue
        lines.append(f"== {name}")
        lines.extend(sorted(body))
    return sorted(lines)


def surface_jar(jar: Path) -> list[str]:
    return dump(jar, class_names(jar))


def surface(aar: Path) -> list[str]:
    if not aar.exists():
        sys.exit(f"找不到 AAR：{aar}\n先执行 ./gradlew :sdk:assembleRelease")
    with tempfile.TemporaryDirectory() as tmp:
        jar = Path(tmp) / "classes.jar"
        with zipfile.ZipFile(aar) as zf:
            try:
                data = zf.read("classes.jar")
            except KeyError:
                sys.exit("AAR 里没有 classes.jar，检查构建产物")
        jar.write_bytes(data)
        return surface_jar(jar)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--aar", type=Path, default=DEFAULT_AAR)
    parser.add_argument("--core-jar", type=Path, default=None)
    parser.add_argument("--update", action="store_true")
    parser.add_argument("--baseline", type=Path, default=BASELINE)
    args = parser.parse_args()

    current = surface(args.aar)
    core_jar = args.core_jar or default_core_jar()
    if core_jar.exists():
        current = sorted(current + surface_jar(core_jar))
    else:
        print(f"警告：找不到 core jar（{core_jar}），本次只校验 AAR；先跑 ./gradlew :core:jar")

    if args.update:
        args.baseline.parent.mkdir(parents=True, exist_ok=True)
        args.baseline.write_text("\n".join(current) + "\n", encoding="utf-8")
        print(f"已冻结 {len(current)} 行公开 API → {args.baseline.relative_to(ROOT)}")
        return 0

    if not args.baseline.exists():
        sys.exit(f"缺少基线 {args.baseline.relative_to(ROOT)}，先跑一次 --update 并提交")

    frozen = [line for line in args.baseline.read_text(encoding="utf-8").splitlines() if line]
    current_set = set(current)
    missing = [line for line in frozen if line not in current_set]
    added = [line for line in current if line not in set(frozen)]

    if missing:
        print("公开 API 发生破坏性变化（少行 / 改签名）：")
        for line in missing[:40]:
            print("  -", line)
        if len(missing) > 40:
            print(f"  ……还有 {len(missing) - 40} 行")
        print("\n如果确认这是有意的破坏性变更，需要主版本号 +1 并重新冻结基线。")
        return 1

    if added:
        print(f"公开 API 有新增 {len(added)} 行（向后兼容，允许）：")
        for line in added[:20]:
            print("  +", line)
        if len(added) > 20:
            print(f"  ……还有 {len(added) - 20} 行")
    else:
        print("公开 API 与基线完全一致。")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
