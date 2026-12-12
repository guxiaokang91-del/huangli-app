package com.example.huangli.ui.i18n

import com.example.huangli.domain.model.AlmanacEncyclopedia
import com.example.huangli.domain.model.AppLanguage
import com.example.huangli.domain.model.LunarDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLocalizationTest {

    @Test
    fun `AppLanguage resolves system locales accurately`() {
        assertEquals(ResolvedLanguage.ZH_HANS, AppLanguage.SYSTEM.resolve(Locale.SIMPLIFIED_CHINESE))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.TRADITIONAL_CHINESE))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-HK")))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-Hant-MO")))
        assertEquals(ResolvedLanguage.EN, AppLanguage.SYSTEM.resolve(Locale.US))
        assertEquals(ResolvedLanguage.EN, AppLanguage.ENGLISH.resolve(Locale.SIMPLIFIED_CHINESE))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.TRADITIONAL_CHINESE.resolve(Locale.US))
        assertEquals(ResolvedLanguage.ZH_HANS, AppLanguage.SIMPLIFIED_CHINESE.resolve(Locale.US))
        assertEquals(ResolvedLanguage.ZH_HANS, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-SG")))
        assertEquals(ResolvedLanguage.ZH_HANS, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-Hans-MY")))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-MY")))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-TH")))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-PH")))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("yue-MY")))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-Hant-MY")))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-Hant-SG")))
        assertEquals(ResolvedLanguage.ZH_HANS, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("zh-Hans-HK")))
        assertEquals(ResolvedLanguage.ZH_HANT, AppLanguage.SYSTEM.resolve(Locale.forLanguageTag("yue-HK")))
        assertEquals(
            ResolvedLanguage.ZH_HANS,
            AppLanguage.SYSTEM.resolveFromList(listOf(Locale.forLanguageTag("ms-MY"), Locale.forLanguageTag("zh-Hans-MY"))),
        )
        assertEquals(
            ResolvedLanguage.ZH_HANT,
            AppLanguage.SYSTEM.resolveFromList(listOf(Locale.forLanguageTag("id-ID"), Locale.forLanguageTag("zh-TW"))),
        )
    }

    @Test
    fun `ZhHantConverter preserves Bazi stems branches and Almanac domain terms`() {
        assertEquals("每日黃曆", ZhHantConverter.convert("每日黄历"))
        assertEquals("天干地支", ZhHantConverter.convert("天干地支"))
        assertEquals("乙丑時", ZhHantConverter.convert("乙丑时"))
        assertEquals("藏干透干", ZhHantConverter.convert("藏干透干"))
        assertEquals("天后", ZhHantConverter.convert("天后"))
        assertEquals("祭謝后土", ZhHantConverter.convert("祭谢后土"))
        assertEquals("稍後更新", ZhHantConverter.convert("稍后更新"))
        assertEquals("穀雨", ZhHantConverter.convert("谷雨"))
        assertEquals("驚蟄", ZhHantConverter.convert("惊蛰"))
        assertEquals("處暑", ZhHantConverter.convert("处暑"))
        assertEquals("餘事勿取", ZhHantConverter.convert("馀事勿取"))
        assertEquals("啟攢", ZhHantConverter.convert("启钻"))
        assertEquals("掃舍", ZhHantConverter.convert("扫舍"))
        assertEquals("理髮", ZhHantConverter.convert("理发"))
        assertEquals("雲端備份", ZhHantConverter.convert("云端备份"))
        assertEquals("古書云", ZhHantConverter.convert("古书云"))
        assertEquals("五行生剋", ZhHantConverter.convert("五行生克"))
        assertEquals("生扶剋洩耗", ZhHantConverter.convert("生扶克泄耗"))
        assertEquals("沖煞", ZhHantConverter.convert("冲煞"))
        assertEquals("避免正面衝突", ZhHantConverter.convert("避免正面冲突"))
    }

    @Test
    fun `English localization translates UI labels and Almanac Bazi domain terms`() {
        assertEquals("Daily Almanac", AppLocalization.localize("每日黄历", ResolvedLanguage.EN))
        assertEquals("Dec 6, 2026", AppLocalization.localize("2026年12月6日", ResolvedLanguage.EN))
        assertEquals("Sun, Dec 6, 2026", AppLocalization.localize("2026年12月6日 星期日", ResolvedLanguage.EN))
        assertEquals("December 2026", AppLocalization.localize("2026年 12月", ResolvedLanguage.EN))
        assertEquals("Sun", AppLocalization.localize("周日", ResolvedLanguage.EN))
        assertEquals("Mon", AppLocalization.localize("周一", ResolvedLanguage.EN))
        assertEquals("Sat", AppLocalization.localize("周六", ResolvedLanguage.EN))
        assertEquals("Sunday", AppLocalization.localize("星期日", ResolvedLanguage.EN))
        assertEquals("Monday", AppLocalization.localize("星期一", ResolvedLanguage.EN))
        assertEquals("Saturday", AppLocalization.localize("星期六", ResolvedLanguage.EN))
        assertEquals("Wedding", AppLocalization.localize("嫁娶", ResolvedLanguage.EN))
        assertEquals("Moving In", AppLocalization.localize("入宅", ResolvedLanguage.EN))
        assertEquals("Start of Spring", AppLocalization.localize("立春", ResolvedLanguage.EN))
        assertEquals("Bing-Wu (Horse)", AppLocalization.localize("丙午年（生肖马）", ResolvedLanguage.EN))
        assertEquals("Clash Pig", AppLocalization.localize("冲猪", ResolvedLanguage.EN))
        assertEquals("Sha East", AppLocalization.localize("煞东", ResolvedLanguage.EN))
        assertEquals("Joy: Southwest", AppLocalization.localize("喜神西南", ResolvedLanguage.EN))
        assertEquals("White Tiger (Dark Path) · Avoid", AppLocalization.localize("白虎（黑道）凶", ResolvedLanguage.EN))
        assertEquals("Lunar Month 7, Day 23", LunarDate(2026, 7, 23, false, "七月廿三").localizedText(ResolvedLanguage.EN))

        val enc = AlmanacEncyclopedia.explainField("冲煞", "冲猪 · 煞东")
        val tcEnc = AppLocalization.localizeEncyclopedia(enc, ResolvedLanguage.ZH_HANT)
        assertEquals("每日沖煞 · 沖豬 · 煞東", tcEnc.title)
        val enEnc = AppLocalization.localizeEncyclopedia(enc, ResolvedLanguage.EN)
        assertEquals("Daily Clash & Sha · Clash Pig · Sha East", enEnc.title)
        assertTrue(enEnc.summary.contains("Clash & Sha"))
    }

    @Test
    fun `All 365 days of 2026 Almanac fields contain zero untranslated CJK characters in English mode`() {
        val calc = com.example.huangli.data.real.TymeCalendarCalculator()
        val yijiEngine = com.example.huangli.data.real.TymeYijiRuleEngine()
        val cjkRegex = Regex("[\u4e00-\u9fff]")
        val misses = linkedMapOf<String, String>()
        var date = java.time.LocalDate.of(2026, 1, 1)
        val end = java.time.LocalDate.of(2026, 12, 31)
        while (!date.isAfter(end)) {
            val facts = calc.calculate(date)
            val yiji = yijiEngine.evaluate(facts)
            val samples = buildList {
                add(facts.lunarDate.localizedText(ResolvedLanguage.EN))
                add(facts.ganzhi.year)
                add(facts.ganzhi.month)
                add(facts.ganzhi.day)
                add(facts.zodiac)
                facts.solarTerm?.let(::add)
                addAll(facts.festivals)
                facts.taoFestivals.forEach { add("道教 · ${it.name}") }
                facts.buddhistFestivals.forEach { add("佛教 · ${it.name}") }
                add(facts.details.taoDateText)
                add(facts.details.buddhistDateText)
                add(facts.details.constellation)
                add(facts.details.starMansion)
                add(facts.details.dayFetalGod)
                add(facts.details.monthFetalGod)
                add(facts.details.liuYao)
                add(facts.details.dayLu)
                add(facts.details.nineStar)
                add(facts.details.twelveDuty)
                add(facts.details.moonPhase)
                add(facts.details.threeYuanNineYun)
                add(facts.details.previousSolarTerm)
                add(facts.details.nextSolarTerm)
                add(facts.details.seasonalPeriod)
                add(facts.details.twelveDeity)
                addAll(facts.details.auspiciousGods)
                addAll(facts.details.inauspiciousGods)
                add(facts.details.phenology)
                add(facts.details.starMansionVerse)
                add("${facts.clash} · ${facts.shaDirection}")
                add(facts.luckyDirections.joinToString(" · "))
                add(facts.pengZu.joinToString("；"))
                yiji.decisions.forEach { add(it.displayName) }
                facts.hours.forEach { h ->
                    add("${h.label} · ${h.pillar}")
                    add(listOf(h.heavenlyDeity, h.eclipticType).filter { it.isNotBlank() }.joinToString(" · "))
                    add(listOf(h.clash, h.shaDirection).filter { it.isNotBlank() }.joinToString(" · "))
                    add(h.suitable.joinToString("、").ifBlank { "无" })
                    add(h.avoid.joinToString("、").ifBlank { "无" })
                }
            }
            for (raw in samples) {
                val en = AppLocalization.localize(raw, ResolvedLanguage.EN)
                if (cjkRegex.containsMatchIn(en)) {
                    misses.putIfAbsent(raw, "$date -> $en")
                }
            }
            date = date.plusDays(1)
        }
        assertTrue("Untranslated items (${misses.size}): " + misses.entries.take(40).joinToString(" | ") { "${it.key}=>${it.value}" }, misses.isEmpty())
    }

    @Test
    fun `Settings Calendar Bazi and Encyclopedia entries contain zero untranslated CJK in English`() {
        val cjk = Regex("[\u4e00-\u9fff]")
        assertEquals("Marital Status: Married (2007)", AppLocalization.localize("婚姻：已婚 · 2007年结婚", ResolvedLanguage.EN))
        assertEquals("Profile: My Chart · Alex", AppLocalization.localize("提醒使用 · 我的命盘 · Alex", ResolvedLanguage.EN))
        assertEquals("Birth Time: 11:33 · Tap to edit", AppLocalization.localize("出生时刻：11:33 · 点击修改", ResolvedLanguage.EN))
        assertEquals("Use My Birth Profile · 1982-08-23", AppLocalization.localize("调用我的出生资料 · 1982-08-23", ResolvedLanguage.EN))
        assertEquals("Day Master · Xin", AppLocalization.localize("日主 · 辛", ResolvedLanguage.EN))

        // Full Bazi chart + FortuneSelection + Encyclopedias zero-CJK check
        val baziCalc = com.example.huangli.data.real.TymeBaziCalculator()
        val chart = baziCalc.calculate(com.example.huangli.domain.model.BaziRequest(java.time.LocalDate.of(1982, 8, 23), 6, 0, com.example.huangli.domain.model.BaziGender.MALE))
        val baziStrings = buildList {
            add(chart.lunarBirthText)
            add(chart.dayMasterProfile.pattern.name)
            add(chart.dayMasterProfile.pattern.basis)
            add(chart.dayMasterProfile.luShen.displayText)
            add(chart.dayMasterProfile.wuGui.displayText)
            add(chart.dayMasterProfile.tianYi.displayText)
            add(chart.dayMasterProfile.wenChang.displayText)
            add(chart.heavenlyStemNote)
            add(chart.earthlyBranchNote)
            addAll(chart.dayMasterProfile.strength.evidence)
        }
        for (raw in baziStrings) {
            val en = AppLocalization.localize(raw, ResolvedLanguage.EN)
            assertTrue("Untranslated Bazi CJK: raw=[$raw] -> en=[$en]", !cjk.containsMatchIn(en))
        }

        // Encyclopedia dialogs zero-CJK check
        val almEntries = listOf(
            AlmanacEncyclopedia.explainField("上一节气", "小雪（2026-11-22 15:23:21）"),
            AlmanacEncyclopedia.explainField("星宿歌诀", "井星造作旺蚕田"),
            AlmanacEncyclopedia.explainField("十二值星", "开"),
            com.example.huangli.domain.model.BaziEncyclopedia.explainStem("辛"),
            com.example.huangli.domain.model.BaziEncyclopedia.explainBranch("亥"),
            com.example.huangli.domain.model.BaziEncyclopedia.explainPattern("正财格", chart.dayMasterProfile.pattern.basis),
        )
        for (rawEntry in almEntries) {
            val locEntry = AppLocalization.localizeEncyclopedia(rawEntry, ResolvedLanguage.EN)
            for (field in listOf(locEntry.badge, locEntry.title, locEntry.summary, locEntry.currentDetail, locEntry.referenceNote)) {
                assertTrue("Untranslated Encyclopedia CJK: [$field] from [${rawEntry.title}]", !cjk.containsMatchIn(field))
            }
        }
    }

    @Test
    fun `New AppLock Widget Ledger and CalendarNotes UI strings contain zero CJK in English`() {
        val cjk = Regex("[\u4e00-\u9fff]")
        assertEquals("Day", com.example.huangli.domain.model.LedgerPeriod.DAY.localizedLabel(ResolvedLanguage.EN))
        assertEquals("週", com.example.huangli.domain.model.LedgerPeriod.WEEK.localizedLabel(ResolvedLanguage.ZH_HANT))

        val newUiStrings = listOf(
            "记账",
            "资料、安全、小组件与偏好设置",
            "安全与桌面小组件",
            "应用密码锁",
            "已开启 · 保护记事、账本与排盘隐私",
            "设置4位数字密码，进入应用时验证",
            "自动锁定时机",
            "立即锁定",
            "离开1分钟后",
            "离开5分钟后",
            "桌面黄历小组件",
            "在手机桌面展示今日农公历、干支宜忌，并支持一键记事与记账",
            "已在桌面添加 1 个小组件 · 自动同步今日黄历",
            "添加到手机桌面",
            "再添加一个",
            "添加方法",
            "添加桌面黄历小组件",
            "vivo / 华为系统桌面限制了应用后台自动放组件，请通过下方桌面方式添加（默认已升级为 4×2 满宽铺满屏幕）。",
            "提示：若桌面已有旧版较窄小组件，按住右侧白点拉到屏幕右边缘（或移除重新添加）即可铺满整行。",
            "系统桌面未弹出确认框：部分手机默认关闭了“桌面快捷方式”权限，或需要直接在桌面添加小组件。",
            "方法一：桌面直接添加（所有机型100%可用）",
            "1. 在手机桌面长按「每日黄历」应用图标，点击菜单中的「小组件 / 微件」即可直接拖到桌面。",
            "2. 或长按手机桌面空白处 → 点击「小组件 / 微件」→ 找到「每日黄历」拖动到桌面。",
            "方法二：开启权限后一键添加",
            "进入应用权限管理，将「桌面快捷方式」设为允许，返回后点击「重新一键添加」。",
            "开启桌面权限",
            "重新一键添加",
            "去手机桌面添加",
            "每日黄历已锁定",
            "请输入 4 位数字密码解锁",
            "请等待 28 秒后重试",
            "密码提示：1234",
            "忘记密码？验证云端账号重置",
            "验证云端账号重置密码锁",
            "设置应用密码锁",
            "关闭应用密码锁",
            "收支分明，离线秒记，支持周期与分类统计",
            "记一笔",
            "编辑账目",
            "本期结余",
            "总收入",
            "总支出",
            "月度支出预算",
            "点击设置预算",
            "剩余 ¥1,280.00",
            "超支 ¥95.50",
            "分类占比统计",
            "已按分类筛选：餐饮",
            "🍜 餐饮",
            "🥬 买菜",
            "🚇 交通",
            "🪙 理财",
            "🧾 报销",
            "微信",
            "支付宝",
            "现金",
            "银行卡",
            "信用卡",
            "选择日期查黄历，或直接添加日程记事",
            "记事",
            "编辑日历记事",
            "日程与记事",
            "日程与记事总览",
            "近期未完",
            "全部记事",
            "#日常",
            "#工作",
            "#纪念日",
            "#生日",
            "#出行",
            "#缴费",
            "12月9日 · 5天后",
            "12月4日 · 今天",
            "提醒 09:30",
            "系统通知权限未开启，提醒将无法弹出横幅或响铃。",
            "开启“闹钟和提醒”精准权限后，日历记事与每日提醒才能准点弹出。",
            "每天准点推送今日宜忌",
            "立即发送测试提醒",
            "单次",
            "每月固定日",
            "每周同日",
            "每天",
            "每年同日",
            "周期批量设置",
            "选择每月固定几号（小月无该日时自动取月末）",
            "批量生成期数",
            "12个月",
            "12周",
            "5年",
            "每月15日",
            "每周五",
            "每年12月4日",
            "↻ 每月15日",
            "周期记事 · 每月15日",
            "将按「每月15日」自动生成 12 条记事（2026-12-15 至 2027-11-15）",
            "仅删本次",
            "删整组",
            "建议开启“闹钟和提醒”精准权限，避免手机锁屏延迟提醒。",
            "当天还没有记事，点击快速记录待办、纪念日或每月固定事项。",
            "已保护",
            "未开启",
            "4位数字密码 · 保护记事与账本",
            "即刻",
            "1分",
            "5分",
            "改密",
            "锁定",
            "已添加 2",
            "今日宜忌 · 快捷记事与记账",
            "添加至桌面",
            "再添一个",
            "教程",
            "日程记事",
            "待办提醒、纪念日与每月固定事项管理",
            "新建记事",
            "今日待办",
            "周期系列",
            "按日查看",
            "已完成",
            "每月固定日 / 周期事项一键批量设置",
            "去设置 ›",
            "共 12 期 · 待完成 11 期",
            "下一期：2026-12-15",
            "点击编辑 ›",
            "查看记事",
            "📌 当日有 3 条待办记事",
            "前往记事 ›",
            "3种规格 (4×2 / 2×2 / 4×3) · 4套新中式配色",
            "挑选样式与配色",
            "桌面小组件样式库",
            "切换配色会实时同步到桌面已添加的所有小组件",
            "配色主题",
            "朱砂宫墙",
            "玄金曜黑",
            "青玉宋韵",
            "琉璃通透",
            "组件规格与版式",
            "经典通书横卡 4×2",
            "岁时台历方卡 2×2",
            "黄历日程大卡 4×3",
            "添加「经典通书横卡」到桌面",
            "12.04 周五",
            "✦ 喜神正南 · 财神正南",
            "📌 09:00 提交月度计划与账单核对",
            "台账记账",
            "多账本 · 账户资产 · 挂账核销 · 导出Excel",
            "导出",
            "全部台账",
            "日常账本",
            "家庭台账",
            "生意经营",
            "人情礼簿",
            "转账",
            "已结清",
            "待收款",
            "待付款",
            "待报销",
            "流水台账",
            "账户资产",
            "应收应付 (2)",
            "分类与往来",
            "记一笔台账",
            "编辑台账流水",
            "金额（支持连加算式，如 35+12.5）",
            "算式合计：¥47.50",
            "银行卡 → 微信",
            "往来：Alex",
            "结余 ¥950.00",
            "一键核销结清",
            "账户净资产合计",
            "流入 +¥1,000.00  ·  流出 −¥200.00",
            "设置「微信」期初余额",
            "待核销挂账 3 笔 ›",
            "往来对象汇总",
            "共 4 笔  ·  收 +¥500.00  支 −¥120.00",
            "个人中心与功能设置",
            "基础个人资料",
            "出生资料与命理",
            "每日提醒设置",
            "显示与多语言",
            "点击设置称呼",
            "默认：男 · 云备份已连接",
            "命理与个人档案",
            "排盘收藏夹",
            "3 份",
            "桌面、提醒与隐私",
            "朱砂 · 已添2",
            "已保护 · 即刻",
            "账号与基础设置",
            "预览全部样式并添加",
            "岁时笺",
            "待办提醒 · 纪念日 · 周期事项",
            "每月固定日 · 周期事项",
            "房贷水电、例会纪念日一键批量生成",
            "批量设置 ›",
            "置顶",
            "搜索分类、备注、账户或往来",
            "加密同步 · 自动保留最新 7 份快照",
            "黄历云账号",
            "排盘档案、日程记事与收支台账跨机加密备份",
            "SHA-256 完整性校验",
            "保留最新 7 份快照",
            "换机一键恢复",
            "自动同步",
            "已存快照（最多7份）",
            "最近备份时间",
            "每24小时在联网且电量充足时自动加密备份，超过 7 份自动覆盖最早记录",
            "最新 7 份云备份",
            "超出自动覆盖旧快照",
            "最新",
            "本机",
            "2 台",
            "账号安全管理",
            "更新云端登录密码",
            "保留本机数据，暂停自动云同步",
            "永久清除云端账号与全部快照",
            "单据/凭证号（支持拍照自动识别）",
            "拍照识单自动填表",
            "自动识别金额、单号与商户 · 照片仅存本机",
            "拍照识单",
            "重拍单据",
            "相册选单",
            "本地单据原图已保存",
            "点击缩略图放大查看 · 不上传服务器与备份",
            "识别到的候选单号（点击切换）：",
            "已自动识别并填入：金额、单号、往来商户（照片仅存本机）",
            "凭证图",
            "本地单据凭证原图",
            "单号：2431200000018923",
            "双指可缩放 · 照片仅保存在手机本地，不上传服务器与云备份",
            "我的择吉列表",
            "注册或登录后使用我的择吉列表。",
            "前往择吉日筛选",
            "暂时没有收藏的吉日时段，在「择吉日」筛选后点击收藏即可保存到这里。",
            "删除择吉收藏",
            "5 条",
            "2026年十一月初十 · 丙午 庚子 辛巳 癸巳",
            "金额",
            "支持连加算式，如 35+12.5",
            "订婚纳采",
            "交易买卖",
            "买房置产",
            "纳财收款",
            "装修修造",
            "动土兴工",
            "安床设帐",
            "入职赴任",
            "祈福许愿",
            "求嗣添丁",
            "开光安神",
            "求医治病",
            "祭祀拜祖",
            "安葬礼俗",
            "自定义事项",
            "输入自定义事项",
            "如：提车、领证、理发、上梁、入学",
            "对应传统黄历宜忌词：交易",
            "请选择参照的传统宜忌类别：",
            "请输入自定义事项名称",
            "提车 · 筛选结果",
            "选择记账币种",
            "搜索代码、名称或符号（如 USD / 美元 / HK$）",
            "输入新分类可替换上方选中项",
            "输入新标签可替换上方选中项",
            "查看密码提示",
            "解锁每日黄历",
            "请验证指纹或面容解锁",
            "使用数字密码",
            "开启生物识别锁",
            "验证指纹或面容后即可启用快捷解锁",
            "请先在手机系统设置中录入指纹或面容",
            "生物识别锁（指纹 / 面容）",
            "检测到手机支持生物识别，点击录入后即可开启",
            "开启后自动搭配数字密码实现指纹/面容秒开",
            "解锁时自动唤起系统指纹或面容验证",
            "密码+生物锁 · 即刻",
            "性别（必填）",
            "出生年月（必填 · 公历）",
            "出生年份",
            "选择月份",
            "选择出生月份",
            "请选择性别",
            "请填写有效的出生年份",
            "请选择出生月份",
            "用于匹配个人黄历与统计服务，注册后可随时补充详细日期与时辰",
            "职业（必填）",
            "兴趣爱好（必填 · 可多选）",
            "请选择您的职业",
            "请至少选择一项兴趣爱好",
            "企业职员",
            "个体经商",
            "自由职业",
            "专业技术",
            "公务员/事业",
            "教育/医疗",
            "在校学生",
            "全职家庭",
            "退休人员",
            "其他职业",
            "传统国学",
            "命理择吉",
            "养生保健",
            "理财记账",
            "旅行摄影",
            "美食烹饪",
            "阅读写作",
            "运动健身",
            "茶道园艺",
            "音乐影视",
            "其他爱好",
            "职业",
            "兴趣爱好（可多选，最多5项）",
            "保存并同步资料",
            "保存资料",
            "已保存并同步到云端",
            "已保存到本机，联网后将自动同步",
            "已保存到本机",
            "3D 风水罗盘",
            "二十四山 · 后天八卦 · 今日吉神方位联动",
            "朝向山",
            "▼ 手机朝向基准线 ▼",
            "3D 立体",
            "2D 平面",
            "已锁定",
            "锁定度数",
            "手动拨盘",
            "实时传感",
            "当前设备未检测到磁力计，已自动切换为手动滑动旋转罗盘",
            "手动模式：左右滑动盘面或点击下方吉神方位即可转动罗盘",
            "磁传感器受干扰，请以「8」字形晃动手机校准并远离强磁物",
            "平放手机可实时测向，倾斜手机呈现 3D 立体视角（左右滑动可手动微调）",
            "今日神煞方位联动",
            "点击方位可定位",
            "打开 3D 风水罗盘 · 实景定位今日财神与喜神",
            "去测向 ›",
            "实景测向",
            "3D罗盘",
            "立极尺",
            "测量记录",
            "三合 · 三元 · 120分金 · 立极尺 · 磁场校验",
            "综合罗盘",
            "三合罗盘",
            "三元罗盘",
            "120分金",
            "磁场正常",
            "轻度干扰",
            "强磁干扰",
            "无磁力计",
            "传感器校验 ›",
            "传感器检查与磁场校验",
            "硬件传感器检测",
            "存测量记录",
            "去立极尺",
            "分享结果",
            "保存测量记录",
            "暂无测量记录",
            "立极复看",
            "房屋类型与底图",
            "别墅",
            "商品房",
            "仓库",
            "古风庭院",
            "小户型",
            "清水房",
            "拍照底图",
            "相册底图",
            "同步罗盘",
            "移动立极尺",
            "移动底图",
            "同时移动",
            "八宅八卦尺",
            "二十四山尺",
            "三合水法尺",
            "三元九宫尺",
            "120分金尺",
            "十字线",
            "八方射线",
            "九宫格",
            "全辅助线",
            "分享立极图",
        )
        for (raw in newUiStrings) {
            val en = AppLocalization.localize(raw, ResolvedLanguage.EN)
            assertTrue("Untranslated new UI string: raw=[$raw] -> en=[$en]", !cjk.containsMatchIn(en))
        }

        // Verify user/person names are never mangled by Bazi stem/zodiac dictionary substitutions
        org.junit.Assert.assertEquals("My Chart", AppLocalization.localizePersonLabel("我的命盘", ResolvedLanguage.EN))
        org.junit.Assert.assertEquals("Recent Chart", AppLocalization.localizePersonLabel("最近排盘", ResolvedLanguage.EN))
        org.junit.Assert.assertEquals("1990-06-15 14:00 Male", AppLocalization.localizePersonLabel("1990-06-15 14:00 男", ResolvedLanguage.EN))
        org.junit.Assert.assertEquals("马小明", AppLocalization.localizePersonLabel("马小明", ResolvedLanguage.EN))
        org.junit.Assert.assertEquals("金先生", AppLocalization.localizePersonLabel("金先生", ResolvedLanguage.EN))
        org.junit.Assert.assertEquals("Profile: 马小明", AppLocalization.localize("提醒使用 · 马小明", ResolvedLanguage.EN))

        // Verify Bazi pillar characters stay authentic Chinese in EN and convert naturally in ZH_HANT
        val allStems = "甲乙丙丁戊己庚辛壬癸"
        val allBranches = "子丑寅卯辰巳午未申酉戌亥"
        org.junit.Assert.assertEquals(allStems, com.example.huangli.ui.common.formatBaziGlyph(allStems, ResolvedLanguage.EN))
        org.junit.Assert.assertEquals(allBranches, com.example.huangli.ui.common.formatBaziGlyph(allBranches, ResolvedLanguage.EN))
        org.junit.Assert.assertEquals(allStems, com.example.huangli.ui.common.formatBaziGlyph(allStems, ResolvedLanguage.ZH_HANT))
        org.junit.Assert.assertEquals(allBranches, com.example.huangli.ui.common.formatBaziGlyph(allBranches, ResolvedLanguage.ZH_HANT))
        org.junit.Assert.assertEquals("Day Master · 辛", com.example.huangli.ui.common.formatBaziGlyph("Day Master · 辛", ResolvedLanguage.EN))
        org.junit.Assert.assertEquals("丙（傷官）", com.example.huangli.ui.common.formatBaziGlyph("丙（伤官）", ResolvedLanguage.ZH_HANT))
    }
}
