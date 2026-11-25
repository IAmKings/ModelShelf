package com.modelshelf.sdk.internal

import android.content.Context
import com.modelshelf.core.ErrorCode
import com.modelshelf.core.LibraryError
import com.modelshelf.core.LibraryException
import com.modelshelf.core.LibraryLayout
import com.modelshelf.core.SdkContract
import com.modelshelf.core.StorageLocation
import com.modelshelf.core.StorageSelection
import com.modelshelf.core.StorageStatus
import com.modelshelf.sdk.LibraryOpen
import com.modelshelf.sdk.internal.store.PathStore
import com.modelshelf.sdk.internal.store.PrivatePathStore
import com.modelshelf.sdk.internal.store.SafPathStore
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * 打开共享库：选位置 → 探能力 → 初始化库身份。
 *
 * 这里的原则是「先把话说清楚」：任何一步失败都返回带状态的结果，
 * 不返回一个看起来能用、实际会静默降级成私有目录的库。
 */
internal object LibraryOpener {

    fun open(context: Context, selection: StorageSelection): LibraryOpen {
        val store = try {
            createStore(context, selection)
        } catch (rejected: Rejection) {
            return LibraryOpen.Rejected(rejected.status, rejected.error)
        }

        return try {
            probe(store)?.let { return it }
            val library = initialize(context, store)
            LibraryOpen.Ready(
                library = library,
                location = library.location,
                status = StorageStatus.AVAILABLE,
            )
        } catch (error: LibraryException) {
            val status = statusFor(error.error.code)
            runCatching { store.close() }
            LibraryOpen.Rejected(status, error.error)
        } catch (error: Exception) {
            val wrapped = LibraryError.of(ErrorCode.IO_ERROR, "打开库失败：${error.message}", error)
            runCatching { store.close() }
            LibraryOpen.Rejected(statusFor(wrapped.code), wrapped)
        }
    }

    private fun createStore(context: Context, selection: StorageSelection): PathStore = when (selection) {
        is StorageSelection.AppPrivate -> privateStore(context)

        is StorageSelection.SharedTree -> {
            requirePersistedGrant(context, selection.treeUri)
            SafPathStore(context, android.net.Uri.parse(selection.treeUri))
        }

        StorageSelection.Auto -> {
            val granted = context.contentResolver.persistedUriPermissions.firstOrNull { it.isWritePermission }
            if (granted != null) SafPathStore(context, granted.uri) else privateStore(context)
        }
    }

    private fun privateStore(context: Context): PathStore =
        PrivatePathStore(File(context.filesDir, SdkContract.DEFAULT_BRAND_DIR))

    private fun requirePersistedGrant(context: Context, treeUri: String) {
        val granted = context.contentResolver.persistedUriPermissions.any {
            it.uri.toString() == treeUri && it.isWritePermission
        }
        if (!granted) {
            throw Rejection(
                StorageStatus.AUTH_REQUIRED,
                LibraryError.of(ErrorCode.DIRECTORY_AUTH_REQUIRED, "共享目录的持久授权已失效"),
            )
        }
    }

    /** 能力探测：目录可读、可建目录、可拿锁。返回非 null 表示应当拒绝打开。 */
    private fun probe(store: PathStore): LibraryOpen.Rejected? {
        try {
            store.list("")
        } catch (error: LibraryException) {
            return LibraryOpen.Rejected(
                StorageStatus.UNAVAILABLE,
                LibraryError.of(ErrorCode.DIRECTORY_UNAVAILABLE, "共享目录当前不可达：${error.error.message}"),
            )
        } catch (error: Exception) {
            return LibraryOpen.Rejected(
                StorageStatus.UNAVAILABLE,
                LibraryError.of(ErrorCode.DIRECTORY_UNAVAILABLE, "共享目录当前不可达：${error.message}", error),
            )
        }

        return try {
            store.ensureDir(LibraryLayout.LOCKS_DIR)
            store.ensureDir(LibraryLayout.PACKAGES_DIR)
            store.ensureDir(LibraryLayout.STAGING_DIR)

            // 锁能力必须当场验证：某些提供方允许读写却不支持随机访问与锁（A15）。
            if (!store.exists(LibraryLayout.LIBRARY_LOCK)) {
                store.createFile(LibraryLayout.LIBRARY_LOCK)
            }
            val handle = LockFile(store, LibraryLayout.LIBRARY_LOCK).tryExclusive()
            if (handle == null) {
                // 另一个进程正在初始化：不算错误，交给调用方重试
                LibraryOpen.Rejected(
                    StorageStatus.AVAILABLE,
                    LibraryError.of(ErrorCode.BUSY, "另一个进程正在初始化共享库，请稍后重试"),
                )
            } else {
                handle.close()
                null
            }
        } catch (error: LibraryException) {
            val status = if (error.error.code == ErrorCode.READ_ONLY_DIRECTORY) {
                StorageStatus.UNSUPPORTED
            } else {
                StorageStatus.UNSUPPORTED
            }
            LibraryOpen.Rejected(status, error.error)
        } catch (error: Exception) {
            LibraryOpen.Rejected(
                StorageStatus.UNSUPPORTED,
                LibraryError.of(ErrorCode.UNSUPPORTED_STORAGE, "提供方不支持共享库所需能力：${error.message}", error),
            )
        }
    }

    private fun initialize(context: Context, store: PathStore): SafeModelLibrary {
        val path = LibraryLayout.LIBRARY_JSON
        val lock = LockFile(store, LibraryLayout.LIBRARY_LOCK).exclusiveOrBusy()
        val identity = try {
            val existing = JsonDocuments.read(store, path)
            when {
                existing == null -> createIdentity(store, path)
                existing.optInt("schemaVersion", -1) > SdkContract.LIBRARY_SCHEMA_VERSION -> throw LibraryException(
                    LibraryError.of(
                        ErrorCode.SCHEMA_UNSUPPORTED,
                        "库格式版本 ${existing.optInt("schemaVersion")} 高于当前 SDK 支持的 " +
                            "${SdkContract.LIBRARY_SCHEMA_VERSION}",
                    ),
                )
                else -> existing
            }
        } finally {
            lock.close()
        }

        val location = StorageLocation(
            kind = store.kind,
            displayName = store.displayName,
            opaqueRootId = store.opaqueRootId,
        )
        // 私有目录不是「共享」，但也不是错误：诊断报告里会标注 APP_PRIVATE_ONLY，
        // 避免用户以为多 App 共享已经生效（不做静默降级）。
        return SafeModelLibrary(store, identity, location, StorageStatus.AVAILABLE, context)
    }

    private fun createIdentity(store: PathStore, path: String): JSONObject {
        val identity = JSONObject()
            .put("schemaVersion", SdkContract.LIBRARY_SCHEMA_VERSION)
            .put("libraryId", UUID.randomUUID().toString())
            .put("createdAtMillis", System.currentTimeMillis())
            .put("brandDir", SdkContract.DEFAULT_BRAND_DIR)
            .put("sdkVersion", SdkContract.SDK_VERSION)
        JsonDocuments.writeAtomic(store, path, identity)
        return identity
    }

    private fun statusFor(code: ErrorCode): StorageStatus = when (code) {
        ErrorCode.DIRECTORY_AUTH_REQUIRED -> StorageStatus.AUTH_REQUIRED
        ErrorCode.DIRECTORY_UNAVAILABLE, ErrorCode.MODEL_MISSING -> StorageStatus.UNAVAILABLE
        ErrorCode.UNSUPPORTED_STORAGE, ErrorCode.READ_ONLY_DIRECTORY, ErrorCode.NON_SEEKABLE -> StorageStatus.UNSUPPORTED
        ErrorCode.SCHEMA_UNSUPPORTED -> StorageStatus.UNSUPPORTED
        else -> StorageStatus.UNAVAILABLE
    }

    private class Rejection(val status: StorageStatus, val error: LibraryError) : Exception(error.message)
}
