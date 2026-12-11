# 构建与测试

## Android 项目

根目录是 Gradle Kotlin DSL 项目，模块为 `app`。README 给出的 Debug 构建命令：

```bash
./gradlew assembleDebug
```

源码使用 Kotlin、Jetpack Compose Material 3、Room/KSP、Coroutines/Flow，并包含 JVM 单元测试和 Android instrumented test 目录。

## 修改流程

1. 在 Android Studio 或兼容的 Android 开发环境中打开仓库根目录。
2. 修改 `app/src/main/java` 或相应资源。
3. 运行 `./gradlew test` 检查 JVM 测试，必要时再运行 `./gradlew connectedAndroidTest`。
4. 使用 `./gradlew assembleDebug` 生成 Debug APK。

## 文档站

中文文档位于 `docs/`，是独立的 VitePress 项目：

```bash
cd docs
npm ci
npm run docs:build
```

站点的 Cloudflare Workers 配置位于仓库根目录的 `wrangler.docs.jsonc`，静态资源目录指向 `docs/.vitepress/dist`。它与 Android 应用配置完全隔离；仓库没有根目录 `wrangler.toml`，也不在文档工作流中调用 Pages。
