#!/usr/bin/env python3
"""检查仓库内 markdown 的相对链接是否指向存在的文件。

只查相对链接（跳过 http(s)、mailto、纯锚点），覆盖 README 与 docs/ 下的文档；
`.trellis/` 是工作流内部产物，不参与门禁。锚点（`#...`）只校验文件存在，不校验标题。
"""

from __future__ import annotations

import re
import sys
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parent.parent
LINK = re.compile(r"\[[^\]]*\]\(([^)\s]+)(?:\s+\"[^\"]*\")?\)")


def markdown_files() -> list[Path]:
    files = [ROOT / "README.md"]
    files += sorted((ROOT / "docs").rglob("*.md"))
    files += sorted((ROOT / "samples").rglob("*.md"))
    return [p for p in files if p.is_file() and ".trellis" not in p.parts]


def check(path: Path) -> list[str]:
    problems: list[str] = []
    text = path.read_text(encoding="utf-8", errors="ignore")
    for raw in LINK.findall(text):
        target = raw.split("#", 1)[0].strip()
        if not target or target.startswith(("http://", "https://", "mailto:", "tel:")):
            continue
        target = unquote(target)
        candidates = [path.parent / target, ROOT / target]
        if not any(c.exists() for c in candidates):
            problems.append(f"{path.relative_to(ROOT)}: 链接目标不存在 -> {raw}")
    return problems


def main() -> int:
    problems: list[str] = []
    files = markdown_files()
    for path in files:
        problems += check(path)
    if problems:
        print(f"发现 {len(problems)} 个失效的相对链接：")
        for item in problems:
            print("  ✗", item)
        return 1
    print(f"检查了 {len(files)} 个 markdown 文件，相对链接全部有效。")
    return 0


if __name__ == "__main__":
    sys.exit(main())
