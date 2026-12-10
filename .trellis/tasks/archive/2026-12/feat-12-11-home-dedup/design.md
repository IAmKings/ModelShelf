# 设计

- `ManagerController` 增 `locationName`（打开成功取 `location.displayName`）。
- `StoragePage` shared 分支：`Panel("共享模型库", friendlyStatus(...))` 内两行（库名 / 查看模型列表）；
  「目录与授权」删掉当前位置行，摘要按 `grantCount` 分两支。
- 页副标题按 `page == 0` 分流；其余页保留状态。
- 脚本：`run_case.py` 的 A63 概要断言由「共享目录已就绪」改为「共享模型库」。
