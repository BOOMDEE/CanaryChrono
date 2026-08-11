# CanaryChrono (金丝雀计时清单)

<p align="center">
  <img src="app/src/main/res/drawable/ic_launcher_foreground.xml" width="120" height="120" alt="CanaryChrono Logo" />
</p>

<p align="center">
  <b>一款优雅、纯粹、测量你真正投入时间的 Android 任务清单应用</b><br>
  <i>A modern, minimalist Android task manager built to measure actual time spent.</i>
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache%202.0-blue.svg" alt="License: Apache 2.0" /></a>
  <a href="https://kotlinlang.org"><img src="https://img.shields.io/badge/Language-Kotlin-purple.svg" alt="Language: Kotlin" /></a>
  <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg" alt="Jetpack Compose" /></a>
  <a href="https://developer.android.com/training/data-storage/room"><img src="https://img.shields.io/badge/Database-Room-009688.svg" alt="Room DB" /></a>
  <a href="https://github.com/yinjiaqi632471"><img src="https://img.shields.io/badge/Author-%E5%B0%B9%E5%98%89%E9%AA%90-orange.svg" alt="Author" /></a>
</p>

---

## 📌 300字应用简介 / Short Summary

**中文简介**：
CanaryChrono（金丝雀计时清单）是一款专为提升真实专注效率打造的 Android 任务管理应用。与传统仅记录“是否完成”的待办软件不同，CanaryChrono 引入实时秒表正计时与时间比对机制，帮助你精准记录在每项任务上实际投入的分钟数，并自动计算与预估时间的偏差率，告别“规划很丰满，执行很骨感”的假性忙碌。应用原生支持 Markdown 格式备注、重复任务规则、多重提醒通知与自定义分类列表。内置语言切换（简体中文/English/跟随系统）与 5 款 Material 3 精美主题配色，全本地离线存储，零数据上报，保障绝对的隐私与流畅体验。

**English Summary**:
CanaryChrono is a modern, privacy-first Android task manager built to measure actual focus time. Unlike ordinary to-do apps that only track completion, CanaryChrono features a live stopwatch timer and automated variance analytics, comparing estimated versus real time spent so you can refine your scheduling habits. It offers full native Markdown formatting for rich task notes, recurring rules, multi-alarm reminders, and custom list tagging. Equipped with bilingual localization (Simplified Chinese & English), 5 customizable Material 3 color themes, and 100% offline local Room persistence, CanaryChrono delivers an intuitive and distraction-free task management experience.

---

## 🌟 核心功能 / Key Features

| 功能 / Feature | 中文说明 | English Description |
| :--- | :--- | :--- |
| ⏱ **秒表正计时 / Stopwatch Timer** | 一键开启正计时，实时记录实际专注时间，计算预估与实际的偏差率。 | One-tap live timer to measure actual time spent and compute scheduling accuracy variance. |
| 📝 **Markdown 备注 / Full Markdown** | 支持 `#` 标题、`**粗体**`、`*斜体*`、`- [x]` 任务清单、引用与代码块完整渲染。 | Native rendering for headers, bold, italics, task checkboxes, quote blocks, and code snippets. |
| 🔁 **重复规则 / Repeat Rules** | 支持每天、每周、每月定时重复，自动生成新一期的待办任务。 | Flexible daily, weekly, and monthly recurrence rules for automated task creation. |
| 🔔 **多重提醒 / Reminders** | 支持单任务添加多条提醒时间，通过 NotificationManager 精准通知。 | Configure multiple scheduled reminders per task with local system notifications. |
| 📂 **自定义列表 / Custom Lists** | 预置“全部”、“每日”系统分类，支持自由创建管理自定义工作/学习列表。 | Built-in "All" & "Daily" smart views plus customizable category tags for project sorting. |
| 🎨 **多语言与主题 / Localization & Theme** | 切换应用语言（中文/英文/跟随系统），内置 5 款 Material 3 色调。 | Switch between Simplified Chinese & English or follow system; select from 5 Material 3 palettes. |
| 🔒 **本地离线隐私 / 100% Local & Private** | 基于 Room (SQLite) 本地存储，无网络要求，零隐私数据上报。 | Powered by local Room database with zero tracking and full offline capabilities. |

---

## 🛠 架构与技术栈 / Tech Stack

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material Design 3)
- **Architecture**: MVVM (Model-View-ViewModel) + Clean Architecture
- **Database**: [Room Persistence Library](https://developer.android.com/training/data-storage/room) (SQLite) + KSP
- **Async Concurrency**: Kotlin Coroutines + Flow (StateFlow)
- **Notifications**: System NotificationManager + Alarm Scheduler

---

## 🚀 编译与构建 / Build & Run

```bash
# 1. Clone the repository
git clone https://github.com/yinjiaqi632471/CanaryChrono.git
cd CanaryChrono

# 2. Build Debug APK using Gradle
./gradlew assembleDebug
```

---

## 📄 开源协议 / License

本项目采用 **Apache License 2.0** 协议开源。 / Distributed under the **Apache License 2.0**.

```
Copyright 2026 尹嘉骐 (Yin Jiaqi)

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

---

## ✍️ 作者信息 / Author

- **作者 / Author**: 尹嘉骐 (Yin Jiaqi)
- **Email**: yinjiaqi632471@gmail.com
- **GitHub**: [@yinjiaqi632471](https://github.com/yinjiaqi632471)
