<div align="center">

# 时间推算 · Time Calc

**日期时间加减，一秒出结果。**

一款完全离线的日期时间推算 Android App：正推/反算、工作日、农历、法定节假日、周号。本地优先，无账号无广告。

<br/>

**[📥 下载最新 APK](https://github.com/benyichan/time-calc/releases/latest)** —— 免编译直装

<br/>

<img src="https://img.shields.io/badge/Kotlin-2.2.21-2E9E76?logo=kotlin&logoColor=white"/>
<img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.12-2E9E76"/>
<img src="https://img.shields.io/badge/minSdk-26-2E9E76"/>
<img src="https://img.shields.io/badge/License-MIT-2E9E76"/>

<br/>

</div>

---

## 为什么做它

日期加减这件事，看似简单实则烦人：

- 「这个项目什么时候到期？」—— 合同上写着 180 天，从今天算要翻日历一个个数
- 「30 个工作日后是哪天？」—— 周末不算、国庆不算、调休补班要加上，手动算必出错
- 「去年今天是星期几？」—— 日期差年份容易，但算星期总得查

时间推算把这些变成**一个输入框**：输入天数，选工作日或自然日，一秒出结果。

---

## 功能特性

| 模块 | 说明 |
|---|---|
| **日期正推** | 选基准日期，输入天数，自然日/工作日，之前/之后，结果带农历+星期+周号 |
| **日期反算** | 选两个日期，自动算年月日差、总天数、周数 |
| **工作日智能** | 自动跳过周末 + 法定节假日，调休补班日正确计入 |
| **法定节假日** | 内置 2026 年国务院假日安排，支持联网更新 |
| **农历** | 结果自动展示农历日期 |
| **周号** | ISO 标准周号 / 自然周号一键切换 |
| **时间推算** | 小时/分钟加减，跨天自动处理 |
| **含本数** | 日期推算支持「含本数」选项 |
| **链式计算** | 推算结果一键「设为基准」，连续推算不用反复输入 |
| **最近10次推算** | 自动记录历史，点击回填参数，改一改就能重算 |
| **一键重置** | 全部状态一键清空回默认 |

---

## 技术栈

- **语言 / 框架**：Kotlin 2.2.21 · Jetpack Compose（BOM 2025.12）· Material 3 · 单 Activity
- **构建**：AGP 8.13.2 · Gradle 8.14.3 · Version Catalog（`libs.versions.toml`）
- **农历**：`cn.6tail:lunar:1.7.7`
- **架构**：`data` / `domain` / `ui` 分层，手动单例注入（无 Hilt/Koin），`domain` 层纯函数全单测

---

## 工程结构

```
app/src/main/java/com/xiaojiaoyin/timecalc/
├── data/          # HolidayStore、HistoryStore、SharedPreferences
├── domain/        # DateCalc、WeekCalc、HolidayCalendar、CalcRecord、LunarText
├── ui/            # DateCalcScreen、TimeCalcScreen、Components、Theme
└── MainActivity.kt
```

---

## 构建

```bash
# 需要 JDK 17+ 与 Android SDK（compileSdk 36）
./gradlew assembleDebug
# 单测
./gradlew testDebugUnitTest
```

APK 输出：`app/build/outputs/apk/debug/app-debug.apk`

---

## 落地页

GitHub Pages 部署在 `docs/index.html`，本地预览：

```bash
cd docs && python -m http.server 8080
```

---

## 开源协议

本项目以 **MIT** 协议开源，详见 [LICENSE](LICENSE)。

<br/>

<div align="center">

Made with love by [@benyichan](https://github.com/benyichan) — 一个把 AI 用在真实生活里的财务人。

</div>