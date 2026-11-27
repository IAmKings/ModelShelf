#!/usr/bin/env python3
"""把 Sonlet 仓库里的真实 ONNX 模型打成 ModelShelf 的模型包。

只复制、只算哈希，不改源文件；产物落在 models/<modelId>/<version>/ 并合并 index.json。
用法：python3 scripts/gen_real_models.py [--source ../Sonlet/app/src/main/assets]
"""
from __future__ import annotations

import argparse
import hashlib
import json
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MODELS = ROOT / "models"

PACKAGES = [
    {
        "modelId": "sensevoice",
        "compatVersion": 1,
        "engine": {"name": "onnxruntime", "version": "1.29.0", "requiredAbis": ["arm64-v8a"]},
        "files": [("sensevoice/model.int8.onnx", "model.int8.onnx")],
    },
    {
        "modelId": "vad-silero",
        "compatVersion": 1,
        "engine": {"name": "onnxruntime", "version": "1.29.0", "requiredAbis": ["arm64-v8a"]},
        "files": [("vad/silero_vad.onnx", "silero_vad.onnx")],
    },
]


def sha256_of(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def content_id(files: list[dict]) -> str:
    ordered = sorted(files, key=lambda item: item["path"])
    payload = json.dumps(ordered, sort_keys=True, separators=(",", ":"), ensure_ascii=False)
    return hashlib.sha256(payload.encode()).hexdigest()


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--source", default="../Sonlet/app/src/main/assets")
    args = parser.parse_args()
    source = (ROOT / args.source).resolve()
    index_path = MODELS / "index.json"
    index = json.loads(index_path.read_text()) if index_path.exists() else {}

    for package in PACKAGES:
        model_dir = MODELS / package["modelId"] / str(package["compatVersion"])
        model_dir.mkdir(parents=True, exist_ok=True)
        files = []
        for src_rel, dst_rel in package["files"]:
            src = source / src_rel
            if not src.exists():
                raise SystemExit(f"源模型不存在：{src}")
            dst = model_dir / dst_rel
            if not dst.exists() or dst.stat().st_size != src.stat().st_size or sha256_of(dst) != sha256_of(src):
                shutil.copyfile(src, dst)
            files.append({"path": dst_rel, "size": dst.stat().st_size, "sha256": sha256_of(dst)})
        digest = content_id(files)
        entry = max(files, key=lambda item: item["size"])["path"]
        manifest = {
            "schemaVersion": 1,
            "modelId": package["modelId"],
            "compatVersion": package["compatVersion"],
            "entry": entry,
            "files": files,
            "engine": package["engine"],
        }
        (model_dir / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n")
        directory = f'{package["modelId"]}/{package["compatVersion"]}'
        index[package["modelId"] if package["compatVersion"] == 1 else f'{package["modelId"]}-v{package["compatVersion"]}'] = {
            "ref": f'{package["modelId"]}@{package["compatVersion"]}#{digest}',
            "dir": directory,
            "contentId": digest,
            "bytes": sum(item["size"] for item in files),
            "real": True,
        }
        print(f'{package["modelId"]}@{package["compatVersion"]} {digest[:16]} {sum(i["size"] for i in files)} 字节')

    index_path.write_text(json.dumps(index, ensure_ascii=False, indent=2, sort_keys=True) + "\n")
    print("已更新", index_path)


if __name__ == "__main__":
    main()
