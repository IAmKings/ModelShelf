# 设计：管理 App 的 pathFor 进度

## 控制器

```kotlin
var pathProgressText by mutableStateOf("—"); private set
var pathProgressFraction by mutableStateOf(0f); private set

fun preparePath(key) = io {
    val result = lib.pathFor(ref) { copied, total ->
        pathProgressFraction = copied.toFloat() / total
        pathProgressText = "复制中 ${describeBytes(copied)} / ${describeBytes(total)}"
    }
    // Shared / Copied(reused) / NeedsSpace / Unavailable / Disabled 各一句文案
    log("pathFor key=$key result=… elapsedMs=… text=$pathProgressText")
}
```

## 界面

模型页在「删除所选 / 查看详情」下加一行「准备路径」，下方按需显示 `PanelNote` + `NativeProgressRibbon`。
进度只在分数 > 0 或文案非初始值时出现，避免空占位。

## 为什么不用 WorkManager

复制是前台页面的即时动作，用户就在看；放进后台服务反而拿不到进度回调。
