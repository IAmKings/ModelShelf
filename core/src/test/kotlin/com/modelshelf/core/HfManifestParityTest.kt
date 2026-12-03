package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 跨语言对拍：`scripts/gen_hf_manifest.py` 生成真实 HF 仓库清单时算出的 contentId，
 * 必须与 Kotlin 的 [PackageContentId] 完全一致。
 *
 * 两个样本：
 * - `openai-community/gpt2` 的 `config.json`（非 LFS，脚本下载后算 sha256）；
 * - `sentence-transformers/all-MiniLM-L6-v2` 的 `onnx/model.onnx`（LFS，直接用 `lfs.oid`，不下载）。
 */
class HfManifestParityTest {

    @Test
    fun nonLfsFileMatchesPythonDigest() {
        val file = ModelFile(
            path = "config.json",
            size = 665,
            sha256 = "0daed7749b4f02b8f76240d5444551d7b08712dab4d0adb8239c56ba823bb7b4",
        )
        assertEquals(
            "ff56039d15c486e5cccbfe845524e10e601b67ef9d30abaf7bdcd7cfa1e41ba4",
            PackageContentId.of(listOf(file)),
        )
    }

    @Test
    fun lfsFileMatchesPythonDigestWithoutDownload() {
        val file = ModelFile(
            path = "onnx/model.onnx",
            size = 90405214,
            sha256 = "6fd5d72fe4589f189f8ebc006442dbb529bb7ce38f8082112682524616046452",
        )
        assertEquals(
            "7ebc9ed4ab9e0a169bde9b15c330740a2c3dadc424195b8162f9a50ba9582167",
            PackageContentId.of(listOf(file)),
        )
    }

    @Test
    fun urlsDoNotChangeDigest() {
        val plain = ModelFile(path = "a.bin", size = 3, sha256 = "a".repeat(64))
        val withUrls = ModelFile(
            path = "a.bin",
            size = 3,
            sha256 = "a".repeat(64),
            url = "https://huggingface.co/x/y/resolve/main/a.bin",
            urls = listOf("https://huggingface.co/x/y/resolve/main/a.bin", "https://hf-mirror.com/x/y/resolve/main/a.bin"),
        )
        assertEquals(PackageContentId.of(listOf(plain)), PackageContentId.of(listOf(withUrls)))
    }
}
