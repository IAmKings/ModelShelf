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

    fun open(
        context: Context,
        selection: StorageSelection,
        confirmForeign: Boolean = false,
        confirmIdentity: Boolean = false,
        allowAllFilesPath: Boolean = false,
    ): LibraryOpen {
        val store = try {
            createStore(context, selection, allowAllFilesPath)
        } catch (rejected: Rejection) {
            return LibraryOpen.Rejected(rejected.status, rejected.error)
        }

        return openWithStore(context, store, confirmForeign, confirmIdentity)
    }

    /**
     * 按默认位置（全盘权限）打开共享库。
     *
     * 只在 [android.os.Environment.isExternalStorageManager] 为真时可用；目录必须已经存在且可写，
     * 不替用户创建影子目录。返回的库和 SAF 库布局完全一致，别的 App 仍可用 SAF 授权到同一目录读取。
     */
    fun openDefaultPath(
        context: Context,
        volume: String = "primary",
        confirmForeign: Boolean = false,
    ): LibraryOpen {
        if (android.os.Build.VERSION.SDK_INT < 30 ||
            !android.os.Environment.isExternalStorageManager()
        ) {
            return LibraryOpen.Rejected(
                StorageStatus.UNSUPPORTED,
                LibraryError.of(
                    ErrorCode.UNSUPPORTED_STORAGE,
                    "按路径打开需要「所有文件访问权限」；没有授权时请改用系统选择器（SAF）",
                ),
            )
        }
        val root = File(com.modelshelf.core.DefaultLocation.filePath(volume))
        if (!root.isDirectory) {
            return LibraryOpen.Rejected(
                StorageStatus.UNAVAILABLE,
                LibraryError.of(
                    ErrorCode.DIRECTORY_UNAVAILABLE,
                    "默认目录不存在：${com.modelshelf.core.DefaultLocation.describe(volume)}；" +
                        "请先让用户用系统选择器创建它",
                ),
            )
        }
        if (!root.canWrite()) {
            return LibraryOpen.Rejected(
                StorageStatus.UNAVAILABLE,
                LibraryError.of(ErrorCode.READ_ONLY_DIRECTORY, "默认目录不可写"),
            )
        }
        val store = PrivatePathStore(
            root,
            kind = com.modelshelf.core.StorageKind.SHARED_TREE,
            displayName = "${com.modelshelf.core.DefaultLocation.RELATIVE_DIR} (全盘权限)",
            opaqueSeed = "allfiles:${com.modelshelf.core.DefaultLocation.describe(volume)}",
        )
        return openWithStore(context, store, confirmForeign, confirmIdentity = false)
    }

    private fun openWithStore(
        context: Context,
        store: PathStore,
        confirmForeign: Boolean,
        confirmIdentity: Boolean,
    ): LibraryOpen {
        return try {
            // PRD §2.1：没有库标记却已有别人的文件时，先问用户，不能直接在人家目录里开工。
            if (!confirmForeign) {
                foreignEntries(store)?.let { foreign ->
                    runCatching { store.close() }
                    return LibraryOpen.RequiresConfirmation(
                        locationOf(store),
                        foreign,
                    )
                }
            }
            probe(store)?.let { return it }
            when (val init = initialize(context, store, confirmIdentity)) {
                is InitResult.Conflict -> {
                    runCatching { store.close() }
                    return LibraryOpen.RequiresIdentityConfirmation(
                        init.location,
                        init.storedLibraryId,
                        init.currentLibraryId,
                    )
                }
                is InitResult.Opened -> {
                    val library = init.library
                    return LibraryOpen.Ready(
                library = library,
                location = library.location,
                        status = StorageStatus.AVAILABLE,
                    )
                }
            }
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

    private fun createStore(
        context: Context,
        selection: StorageSelection,
        allowAllFilesPath: Boolean,
    ): PathStore = when (selection) {
        is StorageSelection.AppPrivate -> privateStore(context)

        is StorageSelection.SharedTree -> {
            requirePersistedGrant(context, selection.treeUri)
            SafPathStore(context, android.net.Uri.parse(selection.treeUri), allowAllFilesPath)
        }

        StorageSelection.Auto -> {
            // PRD §2.2：Auto = 恢复已保存的共享授权；没有授权时要提示用户授权，
            // 不能静默落到 App 私有目录——那会让「共享」变成一句谎话（AGENTS「不做静默降级」）。
            val granted = context.contentResolver.persistedUriPermissions.firstOrNull { it.isWritePermission }
            if (granted != null) {
                SafPathStore(context, granted.uri, allowAllFilesPath)
            } else {
                throw Rejection(
                    StorageStatus.AUTH_REQUIRED,
                    LibraryError.of(
                        ErrorCode.DIRECTORY_AUTH_REQUIRED,
                        "Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，" +
                            "或显式使用 StorageSelection.AppPrivate",
                    ),
                )
            }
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

    /** 返回非 null 表示目录含无关条目且没有库标记，需要用户确认。 */
    private fun foreignEntries(store: PathStore): List<String>? {
        if (store.exists(LibraryLayout.LIBRARY_JSON)) return null
        val entries = runCatching { store.list("") }.getOrElse { return null }
        val foreign = entries
            .map { it.name }
            .filter { it !in LibraryLayout.rootEntries }
        return foreign.ifEmpty { null }
    }

    private fun locationOf(store: PathStore) = StorageLocation(
        kind = store.kind,
        displayName = store.displayName,
        opaqueRootId = store.opaqueRootId,
    )

    private sealed interface InitResult {
        data class Opened(val library: SafeModelLibrary) : InitResult
        data class Conflict(
            val location: StorageLocation,
            val storedLibraryId: String,
            val currentLibraryId: String,
        ) : InitResult
    }

    private fun initialize(context: Context, store: PathStore, confirmIdentity: Boolean): InitResult {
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
        // PRD §2.2：同一个路径重新授权后，若库身份换了，说明这个目录被换掉过。
        // 不能在旧任务的检查点上继续写或删。首次打开没有基线，不拦。
        val currentId = identity.optString("libraryId").ifEmpty { null }
        if (currentId != null) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val knownId = prefs.getString(keyFor(store), null)
            if (knownId != null && knownId != currentId && !confirmIdentity) {
                return InitResult.Conflict(locationOf(store), knownId, currentId)
            }
            prefs.edit().putString(keyFor(store), currentId).apply()
        }

        val location = locationOf(store)
        // 私有目录不是「共享」，但也不是错误：诊断报告里会标注 APP_PRIVATE_ONLY，
        // 避免用户以为多 App 共享已经生效（不做静默降级）。
        return InitResult.Opened(
            SafeModelLibrary(store, identity, location, StorageStatus.AVAILABLE, context),
        )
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

    /** 每个库根一条基线；键里放不透明标识，不写真实路径。 */
    private fun keyFor(store: PathStore): String = "libraryId:" + store.opaqueRootId

    private const val PREFS = "modelshelf-library"

    private class Rejection(val status: StorageStatus, val error: LibraryError) : Exception(error.message)
}
