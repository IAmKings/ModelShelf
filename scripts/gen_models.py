#!/usr/bin/env python3
"""生成验收用的合成模型包目录（等价体积），并写出可直接被 mock_server 提供的目录树。

产物在 models/<modelId>/<compatVersion>/ 下：

    manifest.json      # 与 SDK 的 PackageManifest.toJson() 同构
    <payload files>    # 文件本体，路径与清单一致

内容标识（packageDigest）必须和 Kotlin 侧 PackageContentId.of(files) 完全一致：
「按 path 排序的文件数组 → RFC 8785 规范化 JSON → SHA-256」。这里用
json.dumps(sort_keys=True, separators=(",", ":"), ensure_ascii=False) 复现，
字段只有 ASCII 的 path/sha256/整数 size，因此不需要处理转义差异。

用法：
    python3 scripts/gen_models.py            # 缺失才生成
    python3 scripts/gen_models.py --force    # 重新生成
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
MODELS = ROOT / "models"

MIB = 1024 * 1024


def canonical_files_json(files: list[dict]) -> bytes:
    ordered = sorted(files, key=lambda f: f["path"])
    view = [
        {"path": f["path"], "sha256": f["sha256"], "size": f["size"]}
        for f in ordered
    ]
    return json.dumps(view, sort_keys=True, separators=(",", ":"), ensure_ascii=False).encode("utf-8")


def content_id(files: list[dict]) -> str:
    return hashlib.sha256(canonical_files_json(files)).hexdigest()


def write_payload(path: pathlib.Path, size: int, seed: str) -> str:
    """写出确定性的伪随机内容并返回 SHA-256。

    用计数器哈希当密钥流，而不是 random/os.urandom：同一份脚本重跑会得到
    完全相同的字节，验收证据里的摘要才可复现。
    """
    digest = hashlib.sha256()
    remaining = size
    counter = 0
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("wb") as handle:
        while remaining > 0:
            block = hashlib.sha256(f"{seed}:{counter}".encode()).digest() * 2048  # 64 KiB
            take = min(remaining, len(block))
            chunk = block[:take]
            handle.write(chunk)
            digest.update(chunk)
            remaining -= take
            counter += 1
    return digest.hexdigest()


def build_package(model_id: str, compat_version: int, engine: dict | None, spec: list[tuple[str, int]], force: bool) -> dict:
    directory = MODELS / model_id / str(compat_version)
    directory.mkdir(parents=True, exist_ok=True)
    files: list[dict] = []
    for relative, size in spec:
        target = directory / relative
        if force or not target.exists() or target.stat().st_size != size:
            print(f"  生成 {model_id}/{compat_version}/{relative} ({size} 字节)…", flush=True)
            sha = write_payload(target, size, f"{model_id}/{compat_version}/{relative}")
        else:
            sha = sha256_of(target)
        files.append({"path": relative, "size": size, "sha256": sha})

    files = sorted(files, key=lambda f: f["path"])
    # entry 指向主模型文件（体积最大的那个），而不是字典序第一个
    entry = max(files, key=lambda f: f["size"])["path"]
    payload = {
        "schemaVersion": 1,
        "modelId": model_id,
        "compatVersion": compat_version,
        "entry": entry,
        "totalBytes": sum(f["size"] for f in files),
        "files": files,
        "engine": engine,
    }
    manifest = {
        "dir": f"{model_id}/{compat_version}",
        "contentId": content_id(files),
        "ref": f"{model_id}@{compat_version}#{content_id(files)}",
        "package": payload,
    }
    (directory / "manifest.json").write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n")
    # 服务端返回的清单比存储清单多一层 contentId/ref，便于验收脚本不重算
    (directory / "index.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n")
    return manifest


def sha256_of(path: pathlib.Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        while True:
            chunk = handle.read(MIB)
            if not chunk:
                break
            digest.update(chunk)
    return digest.hexdigest()


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--force", action="store_true", help="重新生成全部文件")
    args = parser.parse_args()

    MODELS.mkdir(parents=True, exist_ok=True)
    index: dict[str, dict] = {}

    # 1) 440MB 级 embedding：单文件，对应 A02/A16 的「已发布实体只有一份」
    index["embedding-large"] = build_package(
        "embedding-large",
        1,
        {"name": "onnyx-runtime", "version": "1.20.0", "requiredAbis": ["arm64-v8a"]},
        [("model.onnx", 440 * MIB)],
        args.force,
    )

    # 2) 150MB 级语音：两个文件，覆盖多文件续传与「部分完成」状态
    index["asr-streaming"] = build_package(
        "asr-streaming",
        1,
        {"name": "sherpa-onnx", "version": "2.0.1", "requiredAbis": ["arm64-v8a", "armeabi-v7a"]},
        [("encoder.onnx", 100 * MIB), ("decoder.onnx", 50 * MIB), ("tokens.txt", 4096)],
        args.force,
    )

    # 3) 真实规模冒烟包：几十 KB，多文件，用来验小文件的校验与 entry 路径
    index["smoke-tiny"] = build_package(
        "smoke-tiny",
        1,
        {"name": "modelshelf-probe", "version": "0.0.1", "requiredAbis": []},
        [("weights.bin", 64 * 1024), ("config.json", 512)],
        args.force,
    )

    # 4) 同模型第二个兼容版本：A11 的「两版本并存」
    index["embedding-large-v2"] = build_package(
        "embedding-large",
        2,
        {"name": "onnyx-runtime", "version": "1.20.0", "requiredAbis": ["arm64-v8a"]},
        [("model.onnx", 440 * MIB + 1024)],
        args.force,
    )

    (MODELS / "index.json").write_text(json.dumps(index, ensure_ascii=False, indent=2) + "\n")

    print("\n可用的模型包：")
    for name, manifest in index.items():
        print(f"  {name:24s} ref={manifest['ref']}  {manifest['package']['totalBytes']} 字节")
    return 0


if __name__ == "__main__":
    sys.exit(main())
