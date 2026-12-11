# 快速开始

## 运行条件

仓库提供的是 Android Gradle 项目。README 给出的构建方式是使用已安装的 Android 开发环境和 Gradle Wrapper；应用的 `minSdk` 为 24，`targetSdk` 为 36。

## 从源码构建

```bash
git clone https://github.com/BOOMDEE/CanaryChrono.git
cd CanaryChrono
./gradlew assembleDebug
```

构建产物位于 Gradle 的 `app/build/outputs/apk/` 目录中。仓库当前没有在 README 中提供发布包下载链接，因此这里不把某个 APK 地址当作官方发行渠道。

## 首次使用

安装 Debug APK 后打开应用。初始数据为空时，应用会准备系统列表“全部”和“每日”；点击右下角的“新建任务”，填写必填的任务标题即可保存。

::: warning 当前项目状态
应用的 Android 包名和源码示例仍是仓库中的 `com.aistudio.canarychrono.app` / `com.example` 配置。文档不替用户推断签名、发布渠道或商店上架信息。
:::
