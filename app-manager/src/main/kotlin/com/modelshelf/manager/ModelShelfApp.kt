package com.modelshelf.manager

import android.app.Application
import io.github.releasekite.ReleaseKite
import io.github.releasekite.core.ReleaseKiteConfig

/**
 * 应用入口只做一件事：把更新器的版本源指到本仓库的 GitHub Release。
 *
 * 资产约定（`.github/workflows/release.yml` 会产出同形状的文件）：
 * `modelshelf-manager-<versionName>.apk`，tag 为 `v<versionName>`。
 * 管理 App 是唯一需要自带更新能力的包，SDK 使用方自己决定怎么更新。
 */
class ModelShelfApp : Application() {

    override fun onCreate() {
        super.onCreate()
        ReleaseKite.initialize(
            context = this,
            config = ReleaseKiteConfig(
                repository = "IAmKings/ModelShelf",
                apkAssetPattern = Regex("""modelshelf-manager-.*\.apk$"""),
                // 首版不启用灰度/强制更新；需要时加 `-update.json` 资产再打开。
                metadataAssetSuffix = null,
            ),
        )
    }
}
