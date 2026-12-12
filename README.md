# 每日黄历（Daily Almanac）Android App

[![官方网站](https://img.shields.io/badge/官方网站-hl.srzxkj.com-B83227?style=flat-square)](https://hl.srzxkj.com/)
[![最新版本](https://img.shields.io/badge/Version-v0.35.8-1F9D63?style=flat-square)](https://hl.srzxkj.com/)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=flat-square)](https://hl.srzxkj.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square)](https://hl.srzxkj.com/)

> **官方网站 & 正式版下载**：[每日黄历官网（https://hl.srzxkj.com）](https://hl.srzxkj.com/)  
> 在线体验传统万年历、今日黄历宜忌、二十四节气、择吉日、八字排盘与客户端最新安装包下载，请访问 **[hl.srzxkj.com](https://hl.srzxkj.com/)**。

**每日黄历（Daily Almanac）** 是一款使用 Kotlin 与 Jetpack Compose 开发的现代传统历法与生活效率 Android 应用，融合传统黄历宜忌、节气历法、传统择吉、八字排盘、日程记事与多币种记账功能，支持简体中文、繁体中文与英文三语界面，并支持加密云端备份。

---

## 官方入口与相关链接

- **每日黄历官方网站**：[https://hl.srzxkj.com](https://hl.srzxkj.com/)
- **最新版本下载与更新日志**：[https://hl.srzxkj.com/](https://hl.srzxkj.com/)
- **账号与隐私数据管理**：[https://hl.srzxkj.com/delete-account](https://hl.srzxkj.com/delete-account)

---

## 核心功能特性（v0.35.8）

- **今日黄历与月览**：农历、道历、佛历、干支、二十四节气、传统与宗教节日、生肖、二十八星宿、胎神、冲煞、吉凶神、彭祖百忌、物候与十二时辰吉凶；月历高速缓存预取，支持纵排日柱展示。
- **传统择吉日**：覆盖入宅、移徙、嫁娶、开市、出行、立券等常用事项及自定义事项参照，支持 30/90 天与周末/时段筛选，可联动个人出生资料排除冲年支/日支时段。
- **八字排盘与大运流年**：支持精确到分钟的公农历排盘，包含四柱、十神、藏干、纳音、空亡、胎元、命宫、身宫、51 类四柱神煞、称骨、旺衰喜用分析、大运流年流月流日及人生走势图。详见 [EVENT_ENGINE_DESIGN.md](docs/EVENT_ENGINE_DESIGN.md) 与 [BAZI_STRENGTH_USE_GOD_ENGINE.md](docs/BAZI_STRENGTH_USE_GOD_ENGINE.md)。
- **日程记事与桌面小组件**：支持单次与周期批量提醒（每日/每周/每月固定日/每年）、分类标签、置顶管理与多尺寸桌面黄历小组件。
- **多币种生活记账与小票识别**：支持多币种记账、收支分类统计、月度预算监控、本地 OCR 小票识别与 CSV 导出。
- **隐私安全与加密云备份**：支持 4 位数字密码锁 + 指纹/面容生物识别锁；云端备份采用端到端 `AES-256-GCM` 加密，保障记事、账本与个人档案安全。
- **简 / 繁 / 英三语原生适配**：完整支持简体中文、传统中文自然转换与英文界面（英文模式下八字四柱干支保留原汁原味汉字）。

---

## 本地构建与运行

1. 使用 Android Studio 打开本项目目录。
2. Gradle JDK 选择 **Embedded JDK（JDK 17+）**。
3. 连接 Android 8.0（API 26）及以上设备或模拟器即可运行。

PowerShell 构建与测试命令：

```powershell
.\gradlew.bat :app:testOfficialDebugUnitTest :app:assembleOfficialRelease :app:bundlePlayRelease
```

---

## 技术栈与版本信息

- **App 版本**：`v0.35.8`（`versionCode 81`）
- **多渠道架构**：`official`（官网直装版）与 `play`（Google Play 16 KB 页大小合规 AAB，`targetSdk = 36`）
- **核心算法库**：Tyme4j 1.5.1
- **第三方开源许可**：见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)

---

更多历法说明、功能介绍与官方正式版安装包，欢迎访问 **[每日黄历官网 · https://hl.srzxkj.com](https://hl.srzxkj.com/)**。
