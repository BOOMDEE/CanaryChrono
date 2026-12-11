---
layout: home
hero:
  name: CanaryChrono
  text: 测量你真正投入的时间
  tagline: 一款纯本地、简洁的 Android 任务清单，用真实计时帮助你校准计划。
  image:
    src: /logo.svg
    alt: CanaryChrono logo
  actions:
    - theme: brand
      text: 快速开始
      link: /guide/quick-start
    - theme: alt
      text: 查看源码
      link: https://github.com/BOOMDEE/CanaryChrono
features:
  - icon: ⏱️
    title: 正计时与偏差
    details: 开始、暂停并累计任务实际用时；完成后对照预计时间查看差值与百分比。
  - icon: 📝
    title: Markdown 备注
    details: 在任务备注中使用标题、粗体、斜体、清单、引用和代码块，并在列表中预览。
  - icon: 🔔
    title: 本地提醒与重复
    details: 为任务设置多条提醒，并按每天、每周或每月生成下一期任务。
  - icon: 🔒
    title: 本地优先
    details: 数据通过 Room 保存在设备本地；仓库文档声明应用不需要网络和不上传隐私数据。
---

## 这是什么？

CanaryChrono（金丝雀计时清单）是一个使用 Kotlin 与 Jetpack Compose 构建的 Android 任务管理应用。它不只记录任务是否完成，还记录你实际投入了多少时间，让计划和执行可以被比较。

## 从这里开始

- [快速开始](/guide/quick-start)：从源码构建 Debug APK。
- [任务与计时](/guide/tasks)：了解新建任务、正计时、手动时长和偏差结果。
- [提醒、重复与列表](/guide/organization)：设置提醒、重复规则和自定义列表。
- [架构与数据](/guide/architecture)：查看 Compose、MVVM、Room 与通知组件的关系。

::: tip 文档范围
本文档基于仓库 README 与 `app/src` 当前实现编写。它描述已存在的行为，不承诺仓库尚未实现的功能。
:::
