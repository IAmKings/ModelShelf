package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ContractModelTest {

    private val digest = "a".repeat(64)

    @Test
    fun `错误码枚举与契约列表逐项一致`() {
        val enumNames = ErrorCode.entries.map { it.name }
        assertEquals(SdkContract.errorCodes, enumNames)
        assertTrue(enumNames.all { name -> ErrorCode.fromCode(name) != null })
        assertEquals(null, ErrorCode.fromCode("NOT_A_CODE"))
    }

    @Test
    fun `错误码顺序即公开文档顺序`() {
        // 顺序本身是契约：业务方可能按 index 做埋点映射，重排会破坏历史数据。
        assertEquals("DIRECTORY_AUTH_REQUIRED", ErrorCode.entries.first().name)
        assertEquals("IO_ERROR", ErrorCode.entries.last().name)
        assertEquals(15, ErrorCode.entries.size)
    }

    @Test
    fun `可重试判定只覆盖瞬时故障`() {
        listOf(ErrorCode.BUSY, ErrorCode.TRANSFER_FAILED, ErrorCode.CLEANUP_PENDING, ErrorCode.IO_ERROR)
            .forEach { assertTrue("$it 应可重试", it.retryableByDefault) }
        listOf(
            ErrorCode.DIRECTORY_AUTH_REQUIRED,
            ErrorCode.SCHEMA_UNSUPPORTED,
            ErrorCode.HASH_MISMATCH,
            ErrorCode.ENGINE_INCOMPATIBLE,
        ).forEach { assertTrue("$it 不应可重试", !it.retryableByDefault) }
    }

    @Test
    fun `ModelRef 校验摘要与版本`() {
        val ref = ModelRef("embedding-v1", 2, digest)
        assertEquals("embedding-v1@2#$digest", ref.toString())

        assertThrows(IllegalArgumentException::class.java) { ModelRef("", 0, digest) }
        assertThrows(IllegalArgumentException::class.java) { ModelRef("m", -1, digest) }
        assertThrows(IllegalArgumentException::class.java) { ModelRef("m", 0, digest.uppercase()) }
        assertThrows(IllegalArgumentException::class.java) { ModelRef("m", 0, "abc") }
        assertThrows(IllegalArgumentException::class.java) { ModelRef("m\u0000", 0, digest) }
    }

    @Test
    fun `内存位置用不透明标识而不是原始 URI`() {
        val uri = "content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary"
        val location = StorageLocation(StorageKind.SHARED_TREE, "Documents/ModelLibrary", StorageLocation.opaqueId(uri))

        assertEquals(16, location.opaqueRootId.length)
        assertTrue(location.opaqueRootId.all { it in "0123456789abcdef" })
        assertTrue("不透明标识不得包含原始 URI", !location.opaqueRootId.contains("content"))
        // 同一 URI 得到同一标识，可作为「是不是同一个库」的判断依据
        assertEquals(location.opaqueRootId, StorageLocation.opaqueId(uri))
        assertTrue(location.opaqueRootId != StorageLocation.opaqueId(uri + "/other"))
    }

    @Test
    fun `目录布局路径与文档一致`() {
        val d = digest
        assertEquals("sdk-library.json", LibraryLayout.LIBRARY_JSON)
        assertEquals("sdk-library.lock", LibraryLayout.LIBRARY_LOCK)
        assertEquals("locks/$d.lock", LibraryLayout.lockFile(d))
        assertEquals("packages/$d", LibraryLayout.packageDir(d))
        assertEquals("packages/$d/manifest.json", LibraryLayout.packageManifest(d))
        assertEquals("packages/$d/ready.json", LibraryLayout.packageReady(d))
        assertEquals("packages/$d/delete.pending", LibraryLayout.packageDeletePending(d))
        assertEquals("packages/$d/payload", LibraryLayout.packagePayload(d))
        assertEquals("packages/$d/payload/model.bin", LibraryLayout.packageEntry(d, "model.bin"))
        assertEquals("staging/$d", LibraryLayout.stagingDir(d))
        assertEquals("staging/$d/download.json", LibraryLayout.stagingDownload(d))
        assertEquals("staging/$d/payload/model.bin", LibraryLayout.stagingEntry(d, "model.bin"))
    }

    @Test
    fun `库只认自己创建的根条目`() {
        assertEquals(
            setOf(
                "sdk-library.json", "sdk-library.lock", "models.policy.json",
                "locks", "packages", "staging", "probes", "migrations",
            ),
            LibraryLayout.rootEntries,
        )
        // 用户放进来的同名业务文件不在集合里，清理逻辑不得删除
        assertTrue("user-notes.txt" !in LibraryLayout.rootEntries)
    }

    @Test
    fun `清单的 entry 必须命中且唯一`() {
        val file = ModelFile("payload/model.bin", 10, "b".repeat(64))
        val manifest = PackageManifest("m", 1, "payload/model.bin", listOf(file))
        assertEquals(file, manifest.entryFile)
        assertEquals(10, manifest.totalBytes)
        assertEquals(manifest.contentId(), manifest.ref().packageDigest)

        assertThrows(IllegalArgumentException::class.java) {
            PackageManifest("m", 1, "missing.bin", listOf(file))
        }
        assertThrows(IllegalArgumentException::class.java) {
            PackageManifest("m", 1, "payload/model.bin", emptyList())
        }
    }

    @Test
    fun `清单结构版本高于 SDK 支持范围时拒绝构造`() {
        val file = ModelFile("a", 1, "c".repeat(64))
        assertThrows(IllegalArgumentException::class.java) {
            PackageManifest("m", 1, "a", listOf(file), schemaVersion = SdkContract.PACKAGE_SCHEMA_VERSION + 1)
        }
    }

    @Test
    fun `清单 JSON 视图包含读取方需要的字段`() {
        val file = ModelFile("payload/model.bin", 10, "d".repeat(64))
        val manifest = PackageManifest("embedding-v1", 3, "payload/model.bin", listOf(file), EngineInfo("sherpa", "2.0.1"))
        val json = CanonicalJson.encode(manifest.toJson())
        listOf("schemaVersion", "modelId", "compatVersion", "entry", "totalBytes", "files", "engine", "sherpa")
            .forEach { assertTrue("清单 JSON 缺少 $it", json.contains(it)) }
        assertTrue(json.contains("\"totalBytes\":10"))
    }
}
