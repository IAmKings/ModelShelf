#!/usr/bin/env python3
"""从 HuggingFace 仓库生成 ModelShelf 的 manifest.json。

设计要点：
- LFS 文件的 `lfs.oid` 就是内容 SHA-256，直接用，不下载；
- 非 LFS 文件（config/tokenizer 这类 KB 级）默认下载一次算 SHA-256，`--offline` 时拒绝；
- 每个文件同时写 `url`（首选）与 `urls`（首选 + hf-mirror 回落），`--no-mirror` 只写一条；
- 生成的 contentId 与 Kotlin `PackageContentId` 使用同一套规范化算法。

用法：
  python3 scripts/gen_hf_manifest.py \
    --repo sentence-transformers/all-MiniLM-L6-v2 --revision main \
    --model-id minilm-l6 --compat-version 1 \
    --include "onnx/*.onnx" \
    --engine-name onnxruntime --engine-version 1.29.0 --engine-abi arm64-v8a \
    --out models/minilm-l6/1
"""

from __future__ import annotations

import argparse
import fnmatch
import hashlib
import json
import sys
import urllib.error
import urllib.request

HF = "https://huggingface.co"
MIRROR = "https://hf-mirror.com"
SCHEMA_VERSION = 1
UA = "modelshelf-hf-manifest/1.0"


def get_json(url: str, token: str | None):
    request = urllib.request.Request(url, headers={"User-Agent": UA})
    if token:
        request.add_header("Authorization", f"Bearer {token}")
    with urllib.request.urlopen(request, timeout=60) as response:
        return json.load(response), response.headers.get("Link")


def next_link(link_header: str | None) -> str | None:
    if not link_header:
        return None
    for part in link_header.split(","):
        section = part.split(";")
        if len(section) < 2:
            continue
        if 'rel="next"' not in section[1]:
            continue
        return section[0].strip().strip("<>")
    return None


def list_files(repo: str, revision: str, token: str | None):
    url = f"{HF}/api/models/{repo}/tree/{revision}?recursive=1&expand=0"
    files = []
    while url:
        payload, link = get_json(url, token)
        files.extend(entry for entry in payload if entry.get("type") == "file")
        url = next_link(link)
    return files


def resolve_url(repo: str, revision: str, path: str, base: str = HF) -> str:
    return f"{base}/{repo}/resolve/{revision}/{path}"


def stream_sha256(url: str, token: str | None) -> tuple[str, int]:
    request = urllib.request.Request(url, headers={"User-Agent": UA})
    if token:
        request.add_header("Authorization", f"Bearer {token}")
    digest = hashlib.sha256()
    total = 0
    with urllib.request.urlopen(request, timeout=60) as response:
        while True:
            chunk = response.read(1 << 20)
            if not chunk:
                break
            digest.update(chunk)
            total += len(chunk)
    return digest.hexdigest(), total


def content_id(files: list[dict]) -> str:
    # 与 Kotlin PackageContentId 对齐：只取 path/sha256/size，按路径排序，
    # 对象键升序、无空白、非 ASCII 原样，再对 UTF-8 取 SHA-256。
    ordered = sorted(files, key=lambda item: item["path"])
    payload = [
        {"path": item["path"], "sha256": item["sha256"], "size": item["size"]} for item in ordered
    ]
    canonical = json.dumps(payload, sort_keys=True, separators=(",", ":"), ensure_ascii=False)
    return hashlib.sha256(canonical.encode("utf-8")).hexdigest()


def matches(path: str, includes: list[str], excludes: list[str]) -> bool:
    if excludes and any(fnmatch.fnmatch(path, pattern) for pattern in excludes):
        return False
    if not includes:
        return True
    return any(fnmatch.fnmatch(path, pattern) for pattern in includes)


def main() -> int:
    parser = argparse.ArgumentParser(description="从 HuggingFace 仓库生成 ModelShelf 清单")
    parser.add_argument("--repo", required=True, help="例如 sentence-transformers/all-MiniLM-L6-v2")
    parser.add_argument("--revision", default="main")
    parser.add_argument("--model-id", required=True)
    parser.add_argument("--compat-version", type=int, default=1)
    parser.add_argument("--include", action="append", default=[], help="glob，可重复")
    parser.add_argument("--exclude", action="append", default=[], help="glob，可重复")
    parser.add_argument("--entry", help="默认取体积最大的文件")
    parser.add_argument("--engine-name")
    parser.add_argument("--engine-version")
    parser.add_argument("--engine-abi", action="append", default=[])
    parser.add_argument("--out", required=True, help="输出目录，例如 models/minilm-l6/1")
    parser.add_argument("--index", default="models/index.json", help="要合并的索引文件")
    parser.add_argument("--dir", help="服务端相对目录，默认 <model-id>/<compat-version>")
    parser.add_argument("--no-mirror", action="store_true", help="只写 HF 一条地址")
    parser.add_argument("--offline", action="store_true", help="不联网算摘要，缺 sha256 即失败")
    parser.add_argument("--skip-non-lfs", action="store_true", help="跳过非 LFS 文件")
    parser.add_argument("--token-env", default="HF_TOKEN", help="Bearer token 的环境变量名")
    args = parser.parse_args()

    token = None
    import os

    if args.token_env and os.environ.get(args.token_env):
        token = os.environ[args.token_env]

    entries = [e for e in list_files(args.repo, args.revision, token) if matches(e["path"], args.include, args.exclude)]
    if not entries:
        print(f"没有匹配的文件（include={args.include}）", file=sys.stderr)
        return 2

    files = []
    for entry in sorted(entries, key=lambda item: item["path"]):
        path = entry["path"]
        lfs = entry.get("lfs") or {}
        if lfs.get("oid"):
            files.append({"path": path, "size": int(lfs["size"]), "sha256": lfs["oid"]})
            continue
        if args.skip_non_lfs:
            print(f"跳过非 LFS 文件：{path}", file=sys.stderr)
            continue
        if args.offline:
            print(
                f"非 LFS 文件没有 sha256，且指定了 --offline：{path}\n"
                f"去掉 --offline 让它读一次，或用 --skip-non-lfs 跳过。",
                file=sys.stderr,
            )
            return 3
        digest, size = stream_sha256(resolve_url(args.repo, args.revision, path), token)
        files.append({"path": path, "size": size, "sha256": digest})

    if not files:
        print("过滤后没有文件可写入清单", file=sys.stderr)
        return 2

    for item in files:
        primary = resolve_url(args.repo, args.revision, item["path"])
        candidates = [primary]
        if not args.no_mirror:
            candidates.append(resolve_url(args.repo, args.revision, item["path"], MIRROR))
        item["url"] = primary
        item["urls"] = candidates

    entry = args.entry or max(files, key=lambda item: item["size"])["path"]
    if not any(item["path"] == entry for item in files):
        print(f"--entry {entry} 不在入选文件里", file=sys.stderr)
        return 2

    digest = content_id(files)
    total_bytes = sum(item["size"] for item in files)
    engine = None
    if args.engine_name or args.engine_version:
        if not (args.engine_name and args.engine_version):
            print("--engine-name 与 --engine-version 必须同时给", file=sys.stderr)
            return 2
        engine = {"name": args.engine_name, "version": args.engine_version, "requiredAbis": args.engine_abi}

    manifest = {
        "schemaVersion": SCHEMA_VERSION,
        "modelId": args.model_id,
        "compatVersion": args.compat_version,
        "entry": entry,
        "totalBytes": total_bytes,
        "files": files,
        "engine": engine,
    }

    from pathlib import Path

    out_dir = Path(args.out)
    out_dir.mkdir(parents=True, exist_ok=True)
    (out_dir / "manifest.json").write_text(json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    rel_dir = args.dir or f"{args.model_id}/{args.compat_version}"
    ref = f"{args.model_id}@{args.compat_version}#{digest}"
    index_path = Path(args.index)
    index = {}
    if index_path.exists():
        index = json.loads(index_path.read_text(encoding="utf-8"))
    index[args.model_id] = {"dir": rel_dir, "contentId": digest, "ref": ref, "package": manifest}
    index_path.parent.mkdir(parents=True, exist_ok=True)
    index_path.write_text(json.dumps(index, indent=1, ensure_ascii=False, sort_keys=True) + "\n", encoding="utf-8")

    print(f"manifest={out_dir / 'manifest.json'}")
    print(f"contentId={digest}")
    print(f"ref={ref}")
    print(f"files={len(files)} totalBytes={total_bytes} entry={entry}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
