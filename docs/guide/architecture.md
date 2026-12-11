# 架构与数据

CanaryChrono 是单模块 Android 应用，主要结构如下：

| 层 | 仓库实现 |
| --- | --- |
| UI | Jetpack Compose、Material 3；主界面在 `TaskListScreen`，任务详情在 `TaskDetailDialog` |
| 状态 | `TaskViewModel` 使用 Kotlin Coroutines/Flow 暴露任务、列表、搜索、语言、主题和当前时间 |
| 数据 | Room `AppDatabase`，包含 `tasks` 与 `task_lists`；`TaskDao` 负责查询和写入 |
| 业务 | `TaskRepository` 处理增删改、开始/暂停计时、完成和重复任务生成 |
| 通知 | `NotificationHelper` 创建通知渠道并用 `AlarmManager` 调度，`ReminderReceiver` 接收广播 |
| 渲染 | `MarkdownText` 在 Compose 中渲染任务备注的标题、强调、清单、引用和代码块 |

`Task` 模型保存标题、备注、列表 ID、完成状态、预计分钟数、累计秒数、手动实际分钟数、重复规则、提醒、计时状态和时间戳。Room 类型转换器负责重复规则与字符串列表的持久化。

::: info 隐私边界
README 和当前代码显示任务数据保存在本地 Room 数据库；仓库未提供云端同步 API。依赖列表中虽然保留了一些 Firebase/网络相关库声明，但当前功能文档不将其推断为任务数据上传功能。
:::
