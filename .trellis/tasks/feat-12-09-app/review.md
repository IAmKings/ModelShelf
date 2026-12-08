# 评审

- 只动 `:app-manager` 的 `ManagerUi.kt`/`ManagerController.kt` 与 `:design` 新增按钮组件；SDK 契约不变。
- 推荐卡片的关闭只写偏好，不撤销授权、不删数据；`撤销本 App 授权` 仍是唯一撤权入口。
- 文案保留验收依赖的四个动作名，A63/A50 可继续按文本点击。
