package com.modelshelf.manager

import android.app.Application
import io.github.releasekite.ReleaseKite
import io.github.releasekite.core.ReleaseKiteConfig
import io.github.releasekite.core.UpdateDefaults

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
                // 显式选择：直连失败两次后按序回退到大陆公共代理（ReleaseKite 0.2.0 的默认清单）。
                // 若网络策略不允许第三方代理，改成 `emptyList()` 即恢复「只直连」。
                downloadMirrors = DOWNLOAD_MIRRORS,
            ),
        )
    }

    companion object {
        /** 更新包的回退线路，与界面「更新线路」展示的是同一份。 */
        val DOWNLOAD_MIRRORS: List<String> = UpdateDefaults.DEFAULT_DOWNLOAD_MIRRORS
    }
}
