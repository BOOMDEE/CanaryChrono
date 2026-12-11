# 语言与主题

设置入口位于主屏幕右上角。语言选项由源码中的 `AppLanguage` 定义：

- 跟随系统
- 简体中文
- English

当选择跟随系统时，应用会根据设备 Locale 是否以 `zh` 开头决定中文或英文界面。

主题颜色通过 `AppThemeColor` 保存到本地偏好设置。仓库 README 说明内置 5 款 Material 3 色调；应用会记住上次选择的语言和主题。

应用设置使用 Android `SharedPreferences` 保存；任务和列表使用 Room 数据库保存。仓库没有实现账号、云同步或服务端登录流程。
