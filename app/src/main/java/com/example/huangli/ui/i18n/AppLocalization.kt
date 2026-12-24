package com.example.huangli.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.example.huangli.domain.model.AppLanguage
import com.example.huangli.domain.model.AppThemeMode
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BirthCalendarType
import com.example.huangli.domain.model.DayMasterStrength
import com.example.huangli.domain.model.ElectionActivity
import com.example.huangli.domain.model.ElectionGrade
import com.example.huangli.domain.model.ElectionVerdict
import com.example.huangli.domain.model.EncyclopediaEntry
import com.example.huangli.domain.model.EventLayer
import com.example.huangli.domain.model.EventTopic
import com.example.huangli.domain.model.FiveElement
import com.example.huangli.domain.model.LedgerEntryType
import com.example.huangli.domain.model.LedgerPeriod
import com.example.huangli.domain.model.LunarDate
import com.example.huangli.domain.model.MarriageStatus
import com.example.huangli.domain.model.ShenshaNature
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object AppLocalization {

    private val enCache = ConcurrentHashMap<String, String>(512)

    private val EXACT_EN: Map<String, String> = mapOf(
        // Navigation & App Shell
        "今日" to "Today",
        "日历" to "Calendar",
        "记账" to "Ledger",
        "我的" to "Me",
        "每日黄历" to "Daily Almanac",
        "黄历数据加载失败" to "Failed to load almanac data",
        "月历数据加载失败" to "Failed to load monthly calendar",

        // Settings & Personalization
        "跟随系统" to "System",
        "简体中文" to "简体中文",
        "繁體中文" to "繁體中文",
        "English" to "English",
        "语言" to "Language",
        "界面语言" to "App Language",
        "浅色" to "Light",
        "深色" to "Dark",
        "显示" to "Display",
        "主题" to "Theme",
        "大号字体" to "Large Text",
        "资料、提醒与收藏" to "Profile, Reminders & Favorites",
        "个人中心与功能设置" to "Profile & Preferences",
        "基础个人资料" to "Basic Profile",
        "出生资料与命理" to "Birth Profile & Bazi",
        "每日提醒设置" to "Daily Reminders",
        "显示与多语言" to "Display & Language",
        "点击设置称呼" to "Tap to set nickname",
        "云备份已连接" to "Cloud synced",
        "本地离线使用" to "Offline mode",
        "云同步" to "Cloud",
        "去登录" to "Sign In",
        "我的择吉" to "Auspicious",
        "命理与个人档案" to "Bazi & Personal Archive",
        "已设置" to "Configured",
        "去设置" to "Set Up",
        "排盘收藏夹" to "Saved Bazi Charts",
        "暂无" to "None",
        "桌面、提醒与隐私" to "Widget, Alerts & Privacy",
        "账号与基础设置" to "Account & General",
        "已登录" to "Signed In",
        "未登录" to "Signed Out",
        "请先设置出生资料或查看一次排盘" to "Set your birth profile or view a Bazi chart first",
        "密码锁与锁定时机" to "App Lock & Auto-Lock Timing",
        "样式与配色" to "Styles & Themes",
        "提供 4×2 经典通书、2×2 岁时台历、4×3 黄历日程三种规格" to "Includes 4×2 Classic Scroll, 2×2 Desk Tile & 4×3 Schedule Board",
        "预览全部样式并添加" to "Preview All Styles & Add",
        "资料、安全、小组件与偏好设置" to "Profile, Security, Widget & Preferences",
        "安全与桌面小组件" to "Security & Home Widget",
        "应用密码锁" to "App Lock",
        "已保护" to "Active",
        "未开启" to "Off",
        "4位数字密码 · 保护记事与账本" to "4-digit PIN · Protects notes & ledger",
        "即刻" to "Now",
        "1分" to "1m",
        "5分" to "5m",
        "改密" to "Edit PIN",
        "锁定" to "Lock",
        "已开启 · 保护记事、账本与排盘隐私" to "Enabled · Protects notes, ledger & charts",
        "设置4位数字密码，进入应用时验证" to "Set a 4-digit PIN required on launch",
        "自动锁定时机" to "Auto-Lock Timing",
        "立即锁定" to "Lock Now",
        "离开1分钟后" to "After 1 min",
        "离开5分钟后" to "After 5 min",
        "桌面黄历小组件" to "Home Screen Almanac Widget",
        "在手机桌面展示今日农公历、干支宜忌，并支持一键记事与记账" to "Show today's lunar date, pillars & suitability on your home screen with quick Note & Ledger actions",
        "添加到手机桌面" to "Add to Home Screen",
        "添加至桌面" to "Add Widget",
        "再添一个" to "Add Another",
        "教程" to "Guide",
        "今日宜忌 · 快捷记事与记账" to "Daily suitability · Quick Note & Ledger",
        "3种规格 (4×2 / 2×2 / 4×3) · 4套新中式配色" to "3 Sizes (4×2 / 2×2 / 4×3) · 4 Neo-Chinese Themes",
        "挑选样式与配色" to "Styles & Themes",
        "快添" to "Pin",
        "再添" to "Add",
        "桌面小组件样式库" to "Home Widget Style Gallery",
        "切换配色会实时同步到桌面已添加的所有小组件" to "Theme changes apply live to all widgets on your home screen",
        "配色主题" to "Color Theme",
        "朱砂宫墙" to "Palace Vermilion",
        "玄金曜黑" to "Obsidian Gold",
        "青玉宋韵" to "Celadon Jade",
        "琉璃通透" to "Crystal Glass",
        "朱砂" to "Vermilion",
        "玄金" to "Obsidian",
        "青玉" to "Celadon",
        "琉璃" to "Glass",
        "组件规格与版式" to "Widget Size & Layout",
        "经典通书横卡" to "Classic Scroll",
        "岁时台历方卡" to "Desk Tile",
        "黄历日程大卡" to "Schedule Board",
        "经典通书横卡 4×2" to "Classic Scroll 4×2",
        "岁时台历方卡 2×2" to "Desk Tile 2×2",
        "黄历日程大卡 4×3" to "Schedule Board 4×3",
        "左历右书双栏满宽，宜忌方位一屏尽览" to "Full-width split scroll with Lunar date, Pillars, Suitability & directions",
        "精致东方手撕台历，小巧百搭不占空间" to "Compact 2×2 Neo-Chinese desk tile with Lunar date & Suitability",
        "黄历宜忌、今日吉时与待办清单一体看板" to "All-in-one Almanac suitability, auspicious hours & tasks board",
        "vivo / 华为系统需从桌面组件库拖入（组件库内左右滑动即可任选 4×2、2×2、4×3 三种尺寸）：" to "vivo & Huawei: Add from Home Screen widget drawer (swipe for 4×2, 2×2, or 4×3):",
        "桌面手动添加 / 权限开启说明（组件库内支持 4×2、2×2、4×3 三种版式）：" to "Manual Home Screen Setup (4×2, 2×2 & 4×3 available in widget drawer):",
        "1. 在桌面长按「每日黄历」应用图标 → 点击「原子组件 / 小组件」→ 左右滑动挑选喜欢的尺寸添加。" to "1. Long-press the Daily Almanac icon on your home screen → Tap 'Widgets' → Swipe to pick 4×2, 2×2, or 4×3.",
        "2. 小米/Redmi：双指捏合桌面空白处 → 点击底部「添加小部件」→ 搜索「每日黄历」左右滑选样式。" to "2. Xiaomi/Redmi: Pinch on home screen → Tap 'Widgets' → Search 'Daily Almanac' and swipe styles.",
        "2. 华为/荣耀：双指捏合桌面空白处 → 点击底部「窗口小工具 / 卡片」→ 找到「每日黄历」选样式添加。" to "2. Huawei/Honor: Pinch on home screen → Tap 'Widgets / Cards' → Pick a 'Daily Almanac' style.",
        "2. OPPO/一加：长按桌面空白处 → 点击底部「卡片 / 插件」→ 找到「每日黄历」选样式添加。" to "2. OPPO/OnePlus: Long-press empty home screen → Tap 'Widgets' → Pick a 'Daily Almanac' style.",
        "2. vivo/iQOO：长按桌面空白处 → 点击「原子组件」→ 找到「每日黄历」左右滑动任选 4×2 / 2×2 / 4×3 拖到桌面。" to "2. vivo/iQOO: Long-press empty home screen → Tap 'Widgets' → Swipe 4×2 / 2×2 / 4×3 on 'Daily Almanac'.",
        "2. 或长按手机桌面空白处 → 点击「小组件 / 微件」→ 找到「每日黄历」任选尺寸拖动到桌面。" to "2. Or long-press empty home screen → Tap 'Widgets' → Drag your preferred 'Daily Almanac' size onto screen.",
        "添加不上？查看 vivo / 小米 / 华为桌面添加步骤" to "Need help? View vivo / Xiaomi / Huawei setup steps",
        "完成" to "Done",
        "+记事" to "+Note",
        "+记账" to "+Log",
        "今日日程与吉时" to "Schedule & Good Hours",
        "吉时：子 丑 卯 午" to "Good hrs: Zi Chou Mao Wu",
        "09:00 提交月度计划与账单核对" to "09:00 Monthly plan & bill review",
        "再添加一个" to "Add Another",
        "添加方法" to "How to Add",
        "添加桌面黄历小组件" to "Add Home Screen Almanac Widget",
        "vivo / 华为系统桌面限制了应用后台自动放组件，请通过下方桌面方式添加（默认已升级为 4×2 满宽铺满屏幕）。" to "vivo & Huawei launchers require adding widgets directly from the home screen (now defaults to full-width 4×2).",
        "提示：若桌面已有旧版较窄小组件，按住右侧白点拉到屏幕右边缘（或移除重新添加）即可铺满整行。" to "Tip: If an existing widget looks narrow, drag its right resize handle to the screen edge (or re-add it) for full width.",
        "系统桌面未弹出确认框：部分手机默认关闭了“桌面快捷方式”权限，或需要直接在桌面添加小组件。" to "Your launcher blocked the automatic popup. Enable 'Home screen shortcuts' permission or add the widget directly from your home screen.",
        "方法一：桌面直接添加（所有机型100%可用）" to "Method 1: Add Directly from Home Screen (Works on All Phones)",
        "1. 在手机桌面长按「每日黄历」应用图标，点击菜单中的「小组件 / 微件」即可直接拖到桌面。" to "1. Long-press the Daily Almanac icon on your home screen, tap 'Widgets', and drag it onto your screen.",
        "2. 小米/Redmi：双指捏合桌面空白处 → 点击底部「添加小部件」→ 搜索「每日黄历」添加到桌面。" to "2. Xiaomi/Redmi: Pinch on home screen → Tap 'Widgets' → Search 'Daily Almanac' and add.",
        "2. 华为/荣耀：双指捏合桌面空白处 → 点击底部「窗口小工具 / 卡片」→ 找到「每日黄历」添加到桌面。" to "2. Huawei/Honor: Pinch on home screen → Tap 'Widgets / Cards' → Add 'Daily Almanac'.",
        "2. OPPO/一加：长按桌面空白处 → 点击底部「卡片 / 插件」→ 找到「每日黄历」添加到桌面。" to "2. OPPO/OnePlus: Long-press empty home screen → Tap 'Widgets' → Add 'Daily Almanac'.",
        "2. vivo/iQOO：长按桌面空白处 → 点击「原子组件 / 小组件」→ 找到「每日黄历」添加到桌面。" to "2. vivo/iQOO: Long-press empty home screen → Tap 'Widgets' → Add 'Daily Almanac'.",
        "2. 或长按手机桌面空白处 → 点击「小组件 / 微件」→ 找到「每日黄历」拖动到桌面。" to "2. Or long-press an empty area on your home screen → Tap 'Widgets' → Drag 'Daily Almanac' onto screen.",
        "方法二：开启权限后一键添加" to "Method 2: Grant Permission & Auto-Pin",
        "进入应用权限管理，将「桌面快捷方式」设为允许，返回后点击「重新一键添加」。" to "Open App Permissions, allow 'Home screen shortcuts', then return and tap 'Retry Pin'.",
        "开启桌面权限" to "Shortcut Permission",
        "重新一键添加" to "Retry Pin",
        "去手机桌面添加" to "Go to Home Screen",
        "今日黄历" to "Today's Almanac",
        "干支 · 宜忌 · 待办" to "Pillars · Suitability · Tasks",
        "+ 记事" to "+ Note",
        "+ 记账" to "+ Ledger",
        "祈福 · 出行 · 纳财 · 签约" to "Blessings · Travel · Wealth · Signing",
        "动土 · 破土 · 远行" to "Earthwork · Groundbreaking · Long Trip",
        "注册登录后可开启跨设备云备份及个人排盘、择吉分析" to "Sign in for cross-device cloud backup, personal Bazi & auspicious date analysis",
        "每日黄历已锁定" to "Daily Almanac Locked",
        "多次输入错误，请稍后再试" to "Too many failed attempts, please wait",
        "密码不正确，请重试" to "Incorrect PIN, please try again",
        "提示" to "Hint",
        "查看密码提示" to "Show PIN Hint",
        "指纹或面容解锁" to "Unlock with Biometrics",
        "解锁每日黄历" to "Unlock Daily Almanac",
        "请验证指纹或面容解锁" to "Verify fingerprint or face to unlock",
        "使用数字密码" to "Use PIN",
        "开启生物识别锁" to "Enable Biometric Lock",
        "验证指纹或面容后即可启用快捷解锁" to "Verify fingerprint or face to enable quick unlock",
        "请先在手机系统设置中录入指纹或面容" to "Please enroll a fingerprint or face in System Settings first",
        "生物识别锁（指纹 / 面容）" to "Biometric Unlock (Fingerprint / Face)",
        "检测到手机支持生物识别，点击录入后即可开启" to "Biometrics supported · Enroll in System Settings to enable",
        "开启后自动搭配数字密码实现指纹/面容秒开" to "Pair with your PIN for instant fingerprint or face unlock",
        "解锁时自动唤起系统指纹或面容验证" to "Automatically prompts system fingerprint or face on lock screen",
        "密码+生物锁" to "PIN + Biometric",
        "退格" to "Backspace",
        "忘记密码？验证云端账号重置" to "Forgot PIN? Reset via Cloud Account",
        "验证云端账号重置密码锁" to "Reset App Lock via Cloud Account",
        "云端登录密码" to "Cloud Account Password",
        "云端密码验证失败，请检查网络或密码" to "Verification failed. Check network or password.",
        "验证并关闭密码锁" to "Verify & Disable Lock",
        "设置应用密码锁" to "Set App Lock PIN",
        "修改应用密码锁" to "Change App Lock PIN",
        "开启后进入应用将需要验证数字密码，保护记事、账目与排盘隐私。" to "Require a PIN when opening the app to protect your notes, ledger, and Bazi charts.",
        "当前数字密码" to "Current PIN",
        "4位数字密码" to "4-Digit PIN",
        "再次输入4位密码" to "Confirm 4-Digit PIN",
        "密码提示（选填，切勿直接写密码）" to "PIN Hint (optional, do not write your PIN)",
        "当前密码不正确" to "Current PIN is incorrect",
        "请输入4位数字密码" to "Please enter a 4-digit PIN",
        "密码提示不能与密码相同" to "Hint cannot be identical to your PIN",
        "密码保存失败，请重试" to "Failed to save PIN, please try again",
        "关闭应用密码锁" to "Disable App Lock",
        "请输入当前密码确认关闭密码锁。" to "Enter your current PIN to disable App Lock.",
        "密码不正确" to "Incorrect PIN",
        "确认关闭" to "Disable Lock",
        "日常工具" to "Daily Tools",
        "每日记账" to "Daily Ledger",
        "登录后使用每日记账" to "Sign in to use Daily Ledger",
        "逐笔记录收入与支出，可查看周、月、季度和年度汇总。" to "Track income & expenses and view weekly, monthly, quarterly, and yearly summaries.",
        "账号与云服务" to "Account & Cloud",
        "黄历云账号" to "Almanac Cloud Account",
        "已登录 · 自动备份、手动备份与云端恢复" to "Signed in · Auto backup, manual backup & cloud restore",
        "注册登录后使用个人排盘、择吉、提醒、记事和记账" to "Sign in to unlock personal Bazi, auspicious dates, reminders, notes & ledger",
        "账号与云备份" to "Account & Cloud Backup",
        "个人资料" to "Personal Profile",
        "称呼" to "Nickname",
        "默认性别" to "Default Gender",
        "男" to "Male",
        "女" to "Female",
        "我的出生资料" to "My Birth Profile",
        "出生资料及其排盘、择吉和人生分析需注册或登录后使用。" to "Sign in to save your birth profile and use personal Bazi, date selection & life analysis.",
        "单独保存自己的出生日期、时刻与性别，排盘和择吉日可直接调用。" to "Save your own birth date, time, and gender for one-tap Bazi charts and date selection.",
        "婚姻：未婚" to "Marital Status: Unmarried",
        "婚姻：未设置（建议补充，避免已婚后仍提示首次结婚）" to "Marital Status: Unset (recommended for accurate marriage timing analysis)",
        "设置出生资料" to "Set Birth Profile",
        "修改出生资料" to "Edit Birth Profile",
        "我的排盘" to "My Bazi Chart",
        "我的择吉日" to "Auspicious Dates",
        "人生分析 · 财运 / 官运 / 婚姻 / 桃花" to "Life Analysis · Wealth / Career / Marriage / Romance",
        "每日提醒" to "Daily Reminders",
        "系统通知权限未开启，提醒将无法弹出横幅或响铃。" to "Notifications are turned off in system settings; alerts cannot pop up or chime.",
        "开启通知" to "Enable",
        "开启“闹钟和提醒”精准权限后，日历记事与每日提醒才能准点弹出。" to "Allow 'Alarms & reminders' so calendar notes and daily alerts fire right on time.",
        "去授权" to "Allow",
        "黄历提醒" to "Daily Almanac Reminder",
        "每天推送今日宜忌" to "Daily notification of suitable & avoid activities",
        "每天准点推送今日宜忌" to "Daily on-time notification of today's suitability",
        "立即发送测试提醒" to "Send Test Reminder Now",
        "黄历提醒时间" to "Almanac Reminder Time",
        "方向旺财" to "Wealth Direction",
        "方向旺财提醒时间" to "Wealth Direction Reminder Time",
        "请先设置上方的出生资料" to "Please set your birth profile above first",
        "当前沿用最近排盘，建议设置出生资料" to "Currently using recent chart; setting birth profile is recommended",
        "每天判断，符合方向日才推送" to "Evaluated daily; notifies only on matching wealth-direction days",
        "身强、中和取财星方位；身弱取印星、比劫方位。" to "Strong/balanced charts favor Wealth directions; weak charts favor Resource & Peer directions.",
        "注册或登录后开启提醒" to "Sign in to enable reminders",
        "收藏排盘" to "Saved Charts",
        "注册或登录后使用排盘收藏。" to "Sign in to save and sync Bazi charts.",
        "我的择吉列表" to "Saved Auspicious Dates",
        "注册或登录后使用我的择吉列表。" to "Sign in to view and sync your saved auspicious dates.",
        "前往择吉日筛选" to "Find Auspicious Dates",
        "暂时没有收藏的吉日时段，在「择吉日」筛选后点击收藏即可保存到这里。" to "No saved auspicious slots yet. Filter dates in Auspicious Dates and bookmark any slot to save it here.",
        "删除择吉收藏" to "Remove Saved Slot",
        "注册或登录" to "Sign In / Register",
        "暂时没有收藏，在八字排盘页点击右上角星标即可收藏。" to "No saved charts yet. Tap the star icon in Bazi Chart to save one.",
        "删除收藏" to "Remove Favorite",
        "最近排盘" to "Recent Chart",
        "我的命盘" to "My Chart",

        // Common Buttons & Dialogs
        "取消" to "Cancel",
        "确定" to "OK",
        "保存" to "Save",
        "关闭" to "Close",
        "知道了" to "Got it",
        "我知道了" to "Got it",
        "重试" to "Retry",
        "返回" to "Back",
        "返回我的" to "Back to Me",
        "返回日历" to "Back to Calendar",
        "返回上一层" to "Back",
        "是" to "Yes",
        "否" to "No",
        "无" to "None",
        "未知" to "Unknown",
        "预览" to "Preview",
        "正在加载…" to "Loading…",

        // Remote Content & Inline Announcement
        "公告" to "Notice",
        "关闭公告" to "Dismiss notice",
        "需要更新后继续使用" to "Update Required",
        "修复已知问题并改善使用体验。" to "Bug fixes and experience improvements.",
        "这是必须安装的版本，更新完成后即可继续使用。" to "This update is required to continue using the app.",
        "更新地址暂不可用" to "Download link is currently unavailable",
        "下载更新" to "Download Update",
        "稍后更新" to "Later",
        "广告链接暂不可用" to "Link unavailable",
        "点击查看详情" to "Tap for details",
        "广告" to "Sponsored",
        "查看" to "Open",
        "无法打开链接" to "Unable to open link",

        // Birth Profile Screen
        "公历" to "Solar",
        "农历" to "Lunar",
        "未设置" to "Unset",
        "未婚" to "Single",
        "已婚" to "Married",
        "请填写出生年份" to "Please enter birth year",
        "已婚请填写实际结婚年份" to "Please enter actual marriage year",
        "请填写出生小时" to "Please enter birth hour",
        "请填写出生分钟" to "Please enter birth minute",
        "出生日期" to "Birth Date",
        "例如 1990" to "e.g. 1990",
        "月份中可选择当年的闰月。" to "Leap months of that lunar year are selectable in the month list.",
        "出生时刻" to "Birth Time",
        "小时 0—23" to "Hour 0–23",
        "分钟 0—59" to "Minute 0–59",
        "24 小时制 · 北京时间" to "24-hour · Beijing Time (UTC+8)",
        "性别" to "Gender",
        "婚姻资料" to "Marital Status",
        "用来区分“首次结婚应期”与“已婚后夫妻关系变化”。" to "Distinguishes first-marriage timing from post-marriage relationship shifts.",
        "实际结婚年份" to "Marriage Year",
        "例如 2007" to "e.g. 2007",
        "日期核对" to "Date Verification",
        "保存后用于我的排盘、择吉日和方向旺财；不会被临时查看的命盘覆盖。" to "Used for My Bazi, Auspicious Dates & Wealth Direction; unaffected by temporary charts.",
        "保存失败，请重试" to "Failed to save, please try again",
        "保存出生资料" to "Save Birth Profile",

        // Cloud Account Screen
        "操作失败，请稍后重试" to "Action failed, please try again later",
        "修改密码" to "Change Password",
        "注销云端账号" to "Delete Cloud Account",
        "注销后，云端账号、设备和所有云备份会被清除，无法恢复。手机本地数据不会删除。" to "Deleting removes your cloud account, devices, and all cloud backups permanently. Local phone data is kept.",
        "原密码" to "Current Password",
        "输入密码确认" to "Enter Password to Confirm",
        "新密码（至少12位）" to "New Password (12+ chars)",
        "再次输入新密码" to "Confirm New Password",
        "请输入密码" to "Please enter password",
        "新密码至少12位，并且两次输入必须一致" to "New password must be at least 12 characters and match both fields",
        "密码修改成功，请使用新密码重新登录" to "Password updated. Please sign in again with your new password.",
        "云端账号已经注销" to "Cloud account has been deleted",
        "确认修改" to "Update Password",
        "确认注销" to "Delete Permanently",
        "恢复这份云备份？" to "Restore this cloud backup?",
        "恢复后，本机的出生资料、收藏、提醒、日历记事和账目会替换为这份备份中的内容。" to "Local birth profile, favorites, reminders, calendar notes, and ledger entries will be replaced by this backup.",
        "恢复完成，数据完整性校验已通过" to "Restore complete · Integrity verified",
        "确认恢复" to "Restore",
        "登录、备份、恢复和设备同步" to "Sign in, backup, restore & device sync",
        "加密同步 · 自动保留最新 7 份快照" to "Encrypted sync · Keeps latest 7 snapshots",
        "黄历云账号" to "Almanac Cloud Vault",
        "排盘档案、日程记事与收支台账跨机加密备份" to "Encrypted cross-device sync for Bazi, Notes & Ledger",
        "SHA-256 完整性校验" to "SHA-256 Verified",
        "保留最新 7 份快照" to "Latest 7 Snapshots",
        "换机一键恢复" to "1-Tap Restore",
        "自动同步" to "Auto Sync",
        "已存快照（最多7份）" to "Snapshots (Max 7)",
        "最近备份时间" to "Last Backup",
        "每24小时在联网且电量充足时自动加密备份，超过 7 份自动覆盖最早记录" to "Auto-backs up every 24h on Wi-Fi/network; older snapshots beyond 7 are rotated out",
        "刷新" to "Refresh",
        "最新 7 份云备份" to "Latest 7 Cloud Backups",
        "超出自动覆盖旧快照" to "Auto-rotates older",
        "最新" to "Latest",
        "本机" to "This Device",
        "未知" to "Unknown",
        "账号安全管理" to "Account Security",
        "更新云端登录密码" to "Update your cloud login password",
        "保留本机数据，暂停自动云同步" to "Keep local data and pause cloud sync",
        "永久清除云端账号与全部快照" to "Permanently delete cloud account & backups",
        "登录" to "Sign In",
        "注册" to "Register",
        "账号" to "Account",
        "称呼（选填）" to "Nickname (optional)",
        "密码（至少12位）" to "Password (12+ chars)",
        "密码" to "Password",
        "再次输入密码" to "Confirm Password",
        "请输入账号和密码" to "Please enter account and password",
        "注册密码至少需要12位" to "Password must be at least 12 characters",
        "两次输入的密码不一致" to "Passwords do not match",
        "性别（必填）" to "Gender (Required)",
        "出生年月（必填 · 公历）" to "Birth Year & Month (Required · Solar)",
        "出生年份" to "Birth Year",
        "选择月份" to "Month",
        "选择出生月份" to "Select Birth Month",
        "请选择性别" to "Please select your gender",
        "请填写有效的出生年份" to "Please enter a valid birth year",
        "请选择出生月份" to "Please select your birth month",
        "用于匹配个人黄历与统计服务，注册后可随时补充详细日期与时辰" to "Used for personalized almanac & analytics; you can add exact day & time anytime",
        "职业（必填）" to "Occupation (Required)",
        "兴趣爱好（必填 · 可多选）" to "Interests & Hobbies (Required · Multi-select)",
        "请选择您的职业" to "Please select your occupation",
        "请至少选择一项兴趣爱好" to "Please select at least one interest",
        "企业职员" to "Office Staff",
        "个体经商" to "Business Owner",
        "自由职业" to "Freelancer",
        "专业技术" to "Tech / Engineer",
        "公务员/事业" to "Public Sector",
        "教育/医疗" to "Education / Medical",
        "在校学生" to "Student",
        "全职家庭" to "Homemaker",
        "退休人员" to "Retired",
        "其他职业" to "Other",
        "传统国学" to "Traditional Culture",
        "命理择吉" to "Bazi & Election",
        "养生保健" to "Wellness & Health",
        "理财记账" to "Finance & Ledger",
        "旅行摄影" to "Travel & Photo",
        "美食烹饪" to "Food & Cooking",
        "阅读写作" to "Reading & Writing",
        "运动健身" to "Sports & Fitness",
        "茶道园艺" to "Tea & Gardening",
        "音乐影视" to "Music & Movies",
        "其他爱好" to "Other",
        "职业" to "Occupation",
        "兴趣爱好（可多选，最多5项）" to "Interests & Hobbies (up to 5)",
        "保存并同步资料" to "Save & Sync Profile",
        "保存资料" to "Save Profile",
        "已保存并同步到云端" to "Saved & synced to cloud",
        "已保存到本机，联网后将自动同步" to "Saved locally; will sync when online",
        "已保存到本机" to "Saved locally",
        "3D 风水罗盘" to "3D Feng Shui Compass",
        "二十四山 · 后天八卦 · 今日吉神方位联动" to "24 Mountains · Bagua · Live Lucky Directions",
        "朝向山" to "Facing",
        "▼ 手机朝向基准线 ▼" to "▼ Heading Reference Line ▼",
        "3D 立体" to "3D View",
        "2D 平面" to "2D Flat",
        "已锁定" to "Locked",
        "锁定度数" to "Lock Deg",
        "手动拨盘" to "Manual",
        "实时传感" to "Live Sensor",
        "当前设备未检测到磁力计，已自动切换为手动滑动旋转罗盘" to "No magnetometer detected; switched to manual swipe rotation",
        "手动模式：左右滑动盘面或点击下方吉神方位即可转动罗盘" to "Manual mode: swipe dial or tap any direction below to rotate",
        "磁传感器受干扰，请以「8」字形晃动手机校准并远离强磁物" to "Magnetic interference detected; move phone in a figure-8 to calibrate",
        "平放手机可实时测向，倾斜手机呈现 3D 立体视角（左右滑动可手动微调）" to "Hold flat for live heading, tilt for 3D view (swipe left/right to adjust)",
        "今日神煞方位联动" to "Today's Almanac Directions",
        "点击方位可定位" to "Tap to point",
        "打开 3D 风水罗盘 · 实景定位今日财神与喜神" to "Open 3D Compass · Locate Wealth & Joy Gods",
        "去测向 ›" to "Open ›",
        "实景测向" to "Live 3D",
        "注册成功，首份云备份已完成" to "Registered & initial cloud backup completed",
        "登录成功，当前数据已备份" to "Signed in & data backed up",
        "注册并备份" to "Register & Backup",
        "登录并备份" to "Sign In & Backup",
        "自动云备份：已开启，每24小时在联网且电量充足时执行" to "Auto Backup: Enabled · Runs every 24h on network & sufficient battery",
        "立即备份完成" to "Backup completed",
        "立即备份" to "Backup Now",
        "备份列表已刷新" to "Backup list refreshed",
        "刷新云端备份" to "Refresh Backups",
        "已退出云端账号" to "Signed out of cloud account",
        "退出登录" to "Sign Out",
        "注销账号" to "Delete Account",
        "最近30份备份" to "Recent 30 Backups",
        "云端还没有备份。" to "No cloud backups yet.",
        "自动备份" to "Auto Backup",
        "手动备份" to "Manual Backup",
        "当前设备" to "This Device",
        "恢复" to "Restore",
        "云端备份已删除" to "Cloud backup deleted",
        "删除云端备份" to "Delete Backup",
        "登录设备" to "Signed-in Devices",
        "暂时没有设备记录。" to "No device records.",
        "（本机）" to " (This device)",
        "设备已移除" to "Device removed",
        "移除" to "Remove",
        "后台内容读取失败" to "Failed to load remote content",
        "云端备份完整性校验失败" to "Cloud backup integrity check failed",
        "备份内容格式不正确" to "Invalid backup format",
        "该备份版本暂不支持恢复" to "This backup version is not supported",
        "备份缺少个人资料" to "Backup is missing profile data",
        "备份缺少记事和账目" to "Backup is missing notes and ledger data",
        "未命名设备" to "Unnamed Device",
        "登录已失效，请重新登录" to "Session expired, please sign in again",
        "服务器返回内容无法识别" to "Unrecognized server response",
        "请先登录云端账号" to "Please sign in to your cloud account first",

        // Ledger Screen
        "逐笔记录，按周期看收支" to "Track entries & view summaries by period",
        "收支分明，离线秒记，支持周期与分类统计" to "Fast offline expense & income tracking with period & category insights",
        "台账记账" to "Ledger Books",
        "多账本 · 账户资产 · 挂账核销 · 导出Excel" to "Multi-book · Assets · Receivables · Excel Export",
        "导出" to "Export",
        "全部台账" to "All Books",
        "+ 新建台账" to "+ New Book",
        "+ 新台账" to "+ New Book",
        "日常账本" to "Daily Book",
        "家庭台账" to "Family Book",
        "生意经营" to "Business Book",
        "人情礼簿" to "Gift Ledger",
        "转账" to "Transfer",
        "已结清" to "Settled",
        "待收款" to "Receivable",
        "待付款" to "Payable",
        "待报销" to "Reimbursable",
        "流水台账" to "Journal",
        "账户资产" to "Accounts",
        "应收应付" to "Receivables",
        "分类与往来" to "Analytics",
        "选择账目时间" to "Select Entry Time",
        "记一笔台账" to "Add Ledger Entry",
        "编辑台账流水" to "Edit Ledger Entry",
        "所属台账" to "Ledger Book",
        "自定义台账名称" to "Custom Book Name",
        "例如：装修台账、门店二部、礼金簿" to "e.g. Renovation, Store #2, Gift Book",
        "金额" to "Amount",
        "支持连加算式，如 35+12.5" to "Supports +/- formula e.g. 35+12.5",
        "金额（支持连加算式，如 35+12.5）" to "Amount (supports +/- e.g. 35+12.5)",
        "连加" to "Add",
        "转账用途" to "Transfer Purpose",
        "台账科目分类" to "Account Category",
        "自定义科目分类" to "Custom Category",
        "输入新分类可替换上方选中项" to "Type a custom category (optional)",
        "选择记账币种" to "Select Currency",
        "搜索代码、名称或符号（如 USD / 美元 / HK$）" to "Search code, name, or symbol (e.g. USD / EUR / HK$)",
        "转出账户" to "From Account",
        "转入账户" to "To Account",
        "资金账户" to "Payment Account",
        "对公账户" to "Corporate Bank",
        "结清 / 挂账状态" to "Settlement Status",
        "往来对象（客户 / 商家 / 亲友，选填）" to "Counterparty (Client / Merchant / Contact)",
        "例如：张总、山姆超市、李四婚宴" to "e.g. Client, Supermarket, Wedding Gift",
        "项目/事由（选填）" to "Project / Tag",
        "单据/凭证号（选填）" to "Voucher / Ref No.",
        "单据/凭证号（支持拍照自动识别）" to "Voucher / Receipt No. (Auto-OCR)",
        "拍照或选图自动提取发票号/单号" to "Snap or pick receipt to auto-fill",
        "拍照识别单据" to "Scan Receipt",
        "正在离线识别单据内容..." to "Scanning receipt offline...",
        "拍照识单自动填表" to "Scan Receipt to Auto-Fill",
        "自动识别金额、单号与商户 · 照片仅存本机" to "Auto-fills amount, voucher & merchant · Stored locally only",
        "拍照识单" to "Camera Scan",
        "重拍单据" to "Retake",
        "相册选单" to "From Photos",
        "查看凭证大图" to "View Full Receipt",
        "本地单据原图已保存" to "Receipt Saved Locally",
        "点击缩略图放大查看 · 不上传服务器与备份" to "Tap to zoom · Never uploaded to server or cloud backup",
        "重新识别" to "Re-scan",
        "移除单据图片" to "Remove Photo",
        "识别到的候选单号（点击切换）：" to "Detected candidate numbers (tap to switch):",
        "单据图片读取失败，请重试" to "Failed to load receipt image, please try again",
        "无法启动系统相机，请检查相机是否可用" to "Unable to open camera",
        "单据照片已保存至本机，未检测到清晰金额/单号，可手动补充" to "Photo saved locally; no clear amount/number detected, enter manually",
        "凭证图" to "Receipt",
        "单据凭证照片" to "Receipt Photo",
        "本地单据凭证原图" to "Local Receipt Photo",
        "本机未找到该凭证原图（可能仅在原记账设备上保存）" to "Receipt photo not found on this device (stored locally on original phone only)",
        "双指可缩放 · 照片仅保存在手机本地，不上传服务器与云备份" to "Pinch to zoom · Stored strictly on-device, never uploaded",
        "台账摘要备注（可选）" to "Memo / Remarks (optional)",
        "请选择转出账户和转入账户。" to "Please select both source and target accounts.",
        "转出账户与转入账户不能相同。" to "Source and target accounts must be different.",
        "保存入账" to "Save Entry",
        "当前余额 = 期初余额 + 累计已结流入 − 累计已结流出（信用卡欠款可填负数）。" to "Balance = Opening + Settled Inflow − Settled Outflow (negative for debt).",
        "期初金额" to "Opening Amount",
        "清零" to "Reset",
        "新建专属台账" to "Create Ledger Book",
        "可按家庭、生意门店、装修工程、婚宴礼簿等独立建账核算。" to "Separate books for family, business, renovation, or gift records.",
        "台账名称" to "Book Name",
        "例如：装修台账、网店经营" to "e.g. Home Renovation, Online Shop",
        "创建" to "Create",
        "房租物业" to "Rent & HOA",
        "进货" to "Inventory",
        "货款回款" to "Sales Receipt",
        "账户互转" to "Account Transfer",
        "信用卡还款" to "Card Repayment",
        "存取提现" to "Cash Deposit/Withdraw",
        "零钱充值" to "Wallet Top-up",
        "备用金划拨" to "Petty Cash",
        "搜索科目、往来对象、账户、项目或凭证号" to "Search category, counterparty, account, tag or voucher",
        "账户净资产合计" to "Net Account Assets",
        "点击任意账户可校准期初余额" to "Tap any account to set opening balance",
        "调期初 ›" to "Opening ›",
        "当前没有未结清的应收、应付或待报销款项。" to "No unsettled receivables, payables, or reimbursements.",
        "在「记一笔」中选择待收款 / 待付款 / 待报销即可进入挂账管理。" to "Select Receivable / Payable / Reimbursable when adding an entry to track it here.",
        "往来对象汇总" to "Counterparty Summary",
        "一键核销结清" to "Mark Settled",
        "记一笔" to "Add Entry",
        "编辑账目" to "Edit Entry",
        "记第一笔账" to "Add First Entry",
        "上一周期" to "Previous Period",
        "下一周期" to "Next Period",
        "本期结余" to "Net Balance",
        "总收入" to "Total Income",
        "总支出" to "Total Expense",
        "月度支出预算" to "Monthly Budget",
        "点击设置预算" to "Tap to set budget",
        "设置月度支出预算" to "Set Monthly Budget",
        "留空或设为 0 表示关闭预算提醒。" to "Leave blank or 0 to turn off monthly budget tracking.",
        "月预算金额" to "Monthly Budget",
        "清除预算" to "Clear Budget",
        "分类占比统计" to "Category Breakdown",
        "暂无该类型记录" to "No entries for this type",
        "搜索分类、账户或备注" to "Search category, account, or note",
        "搜索分类、备注、账户或往来" to "Search category, note, account, or party",
        "全部" to "All",
        "清除" to "Clear",
        "删除" to "Delete",
        "今天" to "Today",
        "昨天" to "Yesterday",
        "明天" to "Tomorrow",
        "自定义分类" to "Custom Category",
        "收支账户（可选）" to "Account (optional)",
        "微信" to "WeChat",
        "支付宝" to "Alipay",
        "现金" to "Cash",
        "银行卡" to "Debit Card",
        "信用卡" to "Credit Card",
        "买菜" to "Groceries",
        "居家" to "Home",
        "通讯" to "Phone & Net",
        "学习" to "Education",
        "数码" to "Digital",
        "理财" to "Returns",
        "报销" to "Reimburse",
        "前一天" to "Previous day",
        "后一天" to "Next day",
        "回到今天" to "Today",
        "收入" to "Income",
        "支出" to "Expense",
        "结余" to "Balance",
        "日" to "Day",
        "周" to "Week",
        "月" to "Month",
        "季度" to "Quarter",
        "年" to "Year",
        "这个时间段还没有账目。" to "No ledger entries for this period.",
        "删除账目" to "Delete Entry",
        "餐饮" to "Dining",
        "购物" to "Shopping",
        "交通" to "Transport",
        "住房" to "Housing",
        "医疗" to "Medical",
        "娱乐" to "Leisure",
        "人情" to "Gifts",
        "其他" to "Other",
        "工资" to "Salary",
        "生意" to "Business",
        "奖金" to "Bonus",
        "投资" to "Investment",
        "兼职" to "Side Income",
        "礼金" to "Cash Gift",
        "金额" to "Amount",
        "分类" to "Category",
        "备注（可选）" to "Note (optional)",
        "请输入正确的金额。" to "Please enter a valid amount.",
        "请填写分类。" to "Please enter a category.",

        // Home Screen
        "从容看今日，安心作安排" to "Clear daily guidance",
        "本地历法" to "Offline Engine",
        "吉祥" to "Blessings",
        "如意" to "Harmony",
        "节气" to "Solar Term",
        "道教" to "Taoist",
        "佛教" to "Buddhist",
        "年柱" to "Year Pillar",
        "月柱" to "Month Pillar",
        "日柱" to "Day Pillar",
        "时柱" to "Hour Pillar",
        "天赦日" to "Heavenly Pardon Day",
        "✦ 道教 · 天赦日" to "✦ Great Auspicious · Heavenly Pardon Day",
        "日期依据" to "Date Basis",
        "今日宜忌" to "Daily Suitability",
        "点击词条查看解释" to "Tap any term",
        "宜" to "Suitable",
        "顺势而为" to "Good for",
        "忌" to "Avoid",
        "暂缓为佳" to "Postpone",
        "当日信息" to "Almanac Details",
        "点击任意词条查看详解" to "Tap any item",
        "历法信息" to "Calendar Facts",
        "点击词条看释义" to "Tap to explain",
        "道历日期" to "Taoist Date",
        "佛历日期" to "Buddhist Date",
        "生肖" to "Zodiac",
        "星座" to "Constellation",
        "星宿" to "28 Mansion",
        "十二值星" to "12 Duty",
        "六曜" to "Six Yao",
        "九星" to "Nine Star",
        "日禄" to "Daily Prosperity",
        "月相" to "Moon Phase",
        "儒略日" to "Julian Day",
        "三元九运" to "Era & Period",
        "干支" to "Ganzhi Pillars",
        "神煞与方位" to "Spirits & Directions",
        "点击神煞与方位看详解" to "Tap to explain",
        "今日胎神" to "Daily Fetal God",
        "本月胎神" to "Month Fetal God",
        "冲煞" to "Clash & Sha",
        "十二天神" to "12 Deity",
        "吉神宜趋" to "Auspicious Spirits",
        "凶神宜忌" to "Inauspicious Spirits",
        "吉神方位" to "Lucky Directions",
        "彭祖百忌" to "PengZu Taboos",
        "节气与物候" to "Solar Terms & Phenology",
        "点击节令与歌诀看详解" to "Tap to explain",
        "三伏数九" to "Dog Days / Cold",
        "物候" to "Phenology",
        "上一节气" to "Prev Solar Term",
        "下一节气" to "Next Solar Term",
        "星宿歌诀" to "Mansion Verse",
        "详解 ›" to "›",
        "时辰宜事" to "Suitable in This Hour",
        "时辰忌事" to "Avoid in This Hour",
        "本条属于具体两个小时时辰内的用事细则参考。" to "Applies to the specific 2-hour Shichen window.",
        "日常行事以“当日宜忌”为主纲，时辰宜忌用于婚礼迎亲、安床、点火开市等讲究具体吉时的场景。" to "Use Daily Suitability as your primary guide; hourly suitability refines timing-sensitive ceremonies like weddings, moving in, or grand openings.",
        "十二时辰详览" to "12 Two-Hour Periods (Shichen)",
        "含早晚子时 · 点击卡片看详解" to "Tap any 2-hour card",
        "黄道" to "Ecliptic",
        "黑道" to "Dark Path",
        "吉" to "Good",
        "平" to "Neutral",
        "凶" to "Avoid",
        "天神" to "Deity",
        "时辰吉神" to "Hourly Auspicious Spirits",
        "点击吉神查看说明" to "Tap any spirit for rule basis",
        "今日十二时辰没有命中常用吉神" to "No common hourly auspicious spirits matched today",
        "详细解读" to "Detailed Explanation",
        "传统与现代参考" to "Cultural & Practical Note",
        "点击“宜”词条查看释义：" to "Tap a Suitable term for meaning:",
        "点击“忌”词条查看释义：" to "Tap an Avoid term for meaning:",
        "宜忌仅供传统文化参考" to "Traditional cultural reference only",
        "这是传统神煞提示，不等于现实中必然发生灾祸。" to "Traditional almanac caution for mindfulness; not a prediction of misfortune.",
        "传统神煞提示不等于现实中必然发生灾祸。" to "Traditional Shensha note for cultural reference; not a literal prediction.",
        "传统民俗参考；实际出行请结合距离、交通和安全情况。" to "Traditional cultural reference; always prioritize real-world safety and travel plans.",

        // Calendar & Notes
        "黄历月览" to "Monthly Almanac",
        "快速选择日期，查看当天信息" to "Pick any date to inspect its daily almanac",
        "选择日期查黄历，或直接添加日程记事" to "Pick a date for almanac details or add a schedule note",
        "记事" to "Note",
        "编辑日历记事" to "Edit Calendar Note",
        "单次" to "One-time",
        "每月固定日" to "Monthly",
        "每周同日" to "Weekly",
        "每天" to "Daily",
        "每年同日" to "Yearly",
        "批量系列" to "Recurring Series",
        "仅删本次" to "Delete This",
        "删整组" to "Delete Series",
        "周期批量设置" to "Recurring & Batch Setup",
        "选择每月固定几号（小月无该日时自动取月末）" to "Pick day of month (auto-clamps to month-end on shorter months)",
        "批量生成期数" to "Batch Occurrences",
        "例如：提交合同、还房贷、交水电、家人生日" to "e.g. Submit contract, mortgage, utilities, birthday",
        "未获得通知权限，请先开启系统通知或仅保存普通记事。" to "Notification permission not granted; enable notifications or save without alert.",
        "建议开启“闹钟和提醒”精准权限，避免手机锁屏延迟提醒。" to "Allow 'Alarms & reminders' for exact on-time alerts when screen is locked.",
        "去开启" to "Enable",
        "当天还没有记事，点击快速记录待办、纪念日或每月固定事项。" to "No notes for this day yet. Tap to add a task, anniversary, or monthly routine.",
        "例如：提交合同、家人生日、复诊提醒" to "e.g. Submit contract, family birthday, checkup",
        "分类标签" to "Category Tag",
        "自定义标签" to "Custom Tag",
        "备注详情（选填）" to "Notes & details (optional)",
        "重要置顶" to "Pin to Top",
        "工作" to "Work",
        "重要" to "Important",
        "纪念日" to "Anniversary",
        "缴费" to "Bills",
        "家庭" to "Family",
        "当天还没有记事，点击快速记录待办或纪念日。" to "No notes for this day yet. Tap to add a task or anniversary.",
        "日程与记事" to "Schedule & Notes",
        "日程记事" to "Notes & Tasks",
        "岁时笺" to "Almanac",
        "待办提醒 · 纪念日 · 周期事项" to "Tasks · Anniversaries · Recurring",
        "待办提醒、纪念日与每月固定事项管理" to "Tasks, reminders, anniversaries & monthly routines",
        "新建记事" to "New Note",
        "今日待办" to "Due Today",
        "周期系列" to "Recurring",
        "按日查看" to "By Date",
        "已完成" to "Done",
        "每月固定日 · 周期事项" to "Monthly & Recurring",
        "房贷水电、例会纪念日一键批量生成" to "Batch-set bills & regular tasks",
        "批量设置 ›" to "Batch Set ›",
        "置顶" to "Pinned",
        "输入新标签可替换上方选中项" to "Type a custom tag (optional)",
        "每月固定日 / 周期事项一键批量设置" to "Batch-set monthly or recurring tasks",
        "去设置 ›" to "Setup ›",
        "还没有设置周期批量记事（如每月固定日还款、交水电或每周例会）。" to "No recurring series yet (e.g. monthly bills, mortgage, or weekly meetings).",
        "批量设置每月固定事项" to "Set Monthly Routine",
        "点击编辑 ›" to "Edit ›",
        "所选日期还没有记事安排。" to "No notes scheduled for this date.",
        "还没有已完成的记事。" to "No completed notes yet.",
        "查看记事" to "View Notes",
        "前往记事 ›" to "Open Notes ›",
        "日程与记事总览" to "Schedule & Notes Overview",
        "近期未完" to "Upcoming",
        "全部记事" to "All Notes",
        "搜索记事标题、标签或内容" to "Search note title, tag, or details",
        "未找到匹配的记事。" to "No matching notes found.",
        "近期没有待完成的记事安排。" to "No upcoming pending notes.",
        "标记未完成" to "Mark incomplete",
        "标记已完成" to "Mark completed",
        "择吉日" to "Auspicious Dates",
        "四击年 · 四击日" to "Four-Strike Year & Day",
        "四击日" to "Four-Strike Day",
        "四击年" to "Four-Strike Year",
        "八字排盘" to "Bazi Natal Chart",
        "注册或登录后，可按所选日期和精确时刻排盘。" to "Sign in to calculate full Four Pillars Bazi charts for any date & minute.",
        "注册或登录后使用" to "Sign in to unlock",
        "八字" to "Bazi",
        "所选日期八字" to "Selected Date Bazi",
        "查看完整排盘" to "Open Full Bazi Chart",
        "上个月" to "Previous Month",
        "月历" to "Calendar",
        "下个月" to "Next Month",
        "添加记事" to "Add Note",
        "查看当日" to "View Day",
        "选择出生时刻" to "Select Birth Time",
        "日常" to "General",
        "未获得通知权限，仍可保存普通记事。" to "Notification permission not granted; note will be saved without push alert.",
        "添加日历记事" to "Add Calendar Note",
        "标题" to "Title",
        "标签" to "Tag",
        "内容" to "Details",
        "到时间提醒" to "Remind on Date",
        "请填写记事标题。" to "Please enter a note title.",
        "提醒时间已经过去，请重新选择。" to "Reminder time has already passed; please choose a future time.",
        "当日记事" to "Notes for Selected Day",
        "删除记事" to "Delete Note",
        "选择提醒时间" to "Select Reminder Time",
        "一" to "M",
        "二" to "T",
        "三" to "W",
        "四" to "T",
        "五" to "F",
        "六" to "S",
        "日" to "S",
        "节" to "F",
        "气" to "T",
        "击" to "!",
        "记" to "•",

        // Bazi Screen
        "四柱 · 称骨 · 大运流年" to "Four Pillars · Bone Weight · Luck Cycles",
        "取消收藏" to "Remove Favorite",
        "出生信息" to "Birth Details",
        "四柱命盘" to "Four Pillars Chart",
        "点击任意格查看详解" to "Tap any cell",
        "四柱" to "Pillar",
        "十神" to "Ten God",
        "天干" to "Stem",
        "地支" to "Branch",
        "藏干" to "Hidden",
        "纳音" to "Na Yin",
        "空亡" to "Void",
        "神煞" to "Shensha",
        "无命中" to "None",
        "未见常用神煞" to "No common Shensha matched",
        "禄神" to "Prosperity (Lu)",
        "天乙贵人" to "Heavenly Nobleman",
        "格局" to "Pattern",
        "命盘信息" to "Chart Attributes",
        "日主旺衰" to "Day Master Strength",
        "查看完整指导" to "Full Guide ›",
        "五鬼" to "Five Ghosts",
        "文昌" to "Academic Star",
        "胎元" to "Fetal Origin",
        "命宫" to "Life Palace",
        "身宫" to "Body Palace",
        "完整指导" to "Comprehensive Guidance",
        "旺衰与喜用神" to "Strength & Favorable Elements",
        "按月令、根气、透干、生扶克泄耗、合冲刑害逐层推导" to "Evaluated step-by-step via Season, Roots, Stems, Support/Drain & Interactions",
        "得令" to "In Season",
        "得地" to "Rooted",
        "得助" to "Supported",
        "有根" to "Has Roots",
        "旺衰依据" to "Strength Breakdown",
        "旺衰" to "Strength",
        "月令" to "Seasonal Command",
        "根气" to "Branch Roots",
        "根数" to "Root Count",
        "结论" to "Verdict",
        "距离均衡" to "Distance to Balance",
        "当前旺衰分" to "Current Strength Score",
        "均衡线" to "Balance Line",
        "50分" to "50 pts",
        "能量牌建议" to "Elemental Balance Suggestion",
        "页面只显示当前命盘得分；能量牌用量由系统根据与均衡线的距离自动建议。" to "Displays current natal score; elemental balance suggestions scale with distance from 50.",
        "从格复核" to "Follow-Pattern Check",
        "判定" to "Result",
        "四层取用" to "Four-Method Useful God",
        "扶抑" to "Balance (Fuyi)",
        "调候" to "Climate (Tiaohou)",
        "通关" to "Mediation (Tongguan)",
        "综合" to "Overall",
        "五行模拟排序" to "Five-Element Priority Ranking",
        "合冲刑害" to "Interactions",
        "逐项权重" to "Component Weights",
        "称骨" to "Bone Weight",
        "大运与流年排盘" to "Major Decade & Annual Luck",
        "选择大运" to "Major Decades (10-Year)",
        "天干作用" to "Heavenly Stem Interactions",
        "地支作用" to "Earthly Branch Interactions",
        "大运神煞" to "Decade Shensha",
        "流年神煞" to "Annual Shensha",
        "流月神煞" to "Monthly Shensha",
        "流日神煞" to "Daily Shensha",
        "分数未变" to "Unchanged",
        "流年身强身弱" to "Annual Day Master Strength",
        "命中依据" to "Rule Basis",
        "本盘解读" to "In This Chart",
        "参考说明" to "Reference Note",
        "顺排" to "Forward Cycle",
        "逆排" to "Reverse Cycle",
        "出生后即起运" to "Starts immediately after birth",
        "未见天干五合" to "No Heavenly Stem combinations",
        "未见明显合、冲、刑、害或破" to "No major combinations, clashes, punishments, or harms",
        "吉神" to "Auspicious",
        "中性" to "Neutral",
        "凶煞" to "Caution",
        "黄道吉日" to "Auspicious Day",
        "黑道日" to "Inauspicious Day",
        "从强" to "Follow Strong",
        "从弱" to "Follow Weak",
        "日主" to "Day Master",
        "根气" to "Roots",
        "不得助" to "No Peer Help",
        "得助" to "Peer Help",
        "有效五行" to "Effective Element ",
        "四土变性" to "Four-Earth Shift",
        "变性为" to " shifts to ",
        "天干合化" to "Stem Combination",
        "生扶总分" to "Support Score",
        "克泄耗总分" to "Drain Score",
        "综合" to "Total ",
        "保留" to "retained ",
        "藏" to " hides ",
        "为强根" to " (Strong Root)",
        "为弱根" to " (Weak Root)",
        "为微根" to " (Minor Root)",
        "无强根" to "No Strong Root",
        "身强" to "Strong",
        "身偏强" to "Slightly Strong",
        "均衡" to "Balanced",
        "身偏弱" to "Slightly Weak",
        "身弱" to "Weak",
        "极弱" to "Very Weak",

        // Election Screen
        "按事项选日 · 按日选时" to "Select auspicious days & 2-hour windows by activity",
        "筛选日期" to "Find Dates",
        "还没有择日收藏" to "No saved date slots yet",
        "筛选后点击时段，在详情中收藏。" to "Run a search and tap any time slot to save it.",
        "通用黄历" to "General Almanac",
        "已保存的筛选结果，点击查看依据或添加日程" to "Saved auspicious slots · Tap for basis or add to system calendar",
        "要办什么事" to "Activity",
        "新居入宅" to "Moving In",
        "搬迁移徙" to "Relocation",
        "结婚嫁娶" to "Wedding",
        "订婚纳采" to "Engagement",
        "开业开市" to "Grand Opening",
        "签约立券" to "Contract Signing",
        "交易买卖" to "Trade & Deals",
        "买房置产" to "Buy Property",
        "纳财收款" to "Collect Wealth",
        "装修修造" to "Renovation",
        "动土兴工" to "Groundbreaking",
        "安床设帐" to "Set Bed",
        "入职赴任" to "Take Office",
        "祈福许愿" to "Prayer",
        "求嗣添丁" to "Offspring",
        "开光安神" to "Consecration",
        "求医治病" to "Medical Care",
        "祭祀拜祖" to "Worship",
        "安葬礼俗" to "Burial",
        "自定义事项" to "Custom",
        "自定义" to "Custom",
        "热门查询" to "Popular",
        "生活吉日" to "Daily Life",
        "财产吉日" to "Wealth",
        "建筑吉日" to "Building",
        "雇庸" to "Hiring",
        "按公历" to "Solar",
        "按农历" to "Lunar",
        "评级标准：同时满足「日宜 + 时宜 + 黄道吉时 + 不冲命盘」为优先；不犯忌但少一项以上为备选。" to "Criteria: Preferred meets all 4 (Day + Hour Suitable, Auspicious Hour, No Clash); Alternative avoids taboos but misses 1+.",
        "输入自定义事项" to "Custom Activity",
        "如：提车、领证、理发、上梁、入学" to "e.g. Car pickup, Haircut, Beam raising, School",
        "提车" to "Car Pickup",
        "领证" to "Registration",
        "祈福吉事" to "Prayer & Blessing",
        "宴请聚会" to "Gathering & Banquet",
        "开业庆典" to "Opening Event",
        "出行办事" to "Travel & Errand",
        "营建修缮" to "Construction",
        "请选择参照的传统宜忌类别：" to "Select matching classical almanac category:",
        "请输入自定义事项名称" to "Please enter a custom activity name",
        "请输入或选择要办理的事项" to "Please enter or select an activity",
        "筛选结果" to "Results",
        "时段依据" to "Slot Basis",
        "黄历择日" to "Auspicious Selection",
        "日期范围" to "Date Window",
        "可用时段" to "Preferred Hours",
        "全天" to "All Day",
        "白天 7—21时" to "Daytime 07–21",
        "9—18时" to "09:00–18:00",
        "只看周末" to "Weekends Only",
        "出生命盘对照（可选）" to "Personal Bazi Compatibility (Optional)",
        "不选则按通用黄历筛选；最多选两人，婚嫁可对照双方。" to "Leave unselected for general almanac; select up to 2 charts (e.g., bride & groom).",
        "已提供我的出生资料，可切换通用黄历或选择其他命盘；最多两人。" to "Your birth profile is ready; switch to general almanac or compare up to 2 charts.",
        "在“我的”设置出生资料，或在八字排盘中收藏出生信息，即可在这里调用。" to "Save your Birth Profile in Me or star a Bazi chart to select it here.",
        "排除冲所选命盘年支、日支的时段" to "Exclude days/hours clashing with selected Year or Day Branch",
        "个人对照显示十神和冲合关系；优先级以事项宜忌为主。" to "Shows Ten-God & Clash/Harmony alignment alongside primary almanac suitability.",
        "开始择日" to "Find Auspicious Dates",
        "筛选未完成" to "Search incomplete",
        "显示资料不足及未入选的日期、时段" to "Show excluded & insufficient-data slots",
        "暂无符合条件的日期" to "No matching dates in this range",
        "可以查看未入选原因，或调整事项、日期范围与可用时段。" to "Try expanding the date window, hours, or inspect excluded slots.",
        "查看依据与排盘 ›" to "View Basis & Pillars ›",
        "收藏时段" to "Save Slot",
        "查看当日黄历" to "Open Day Almanac",
        "添加到系统日历" to "Add to System Calendar",
        "在日历中选择提醒时间并确认保存。" to "Confirm reminder time and save in your calendar app.",
        "未找到可添加日程的日历应用，可以先收藏此时段" to "No calendar app found; you can bookmark this slot here instead",
        "所选命盘关系对照" to "Personal Chart Compatibility",
        "优先候选" to "Preferred",
        "备选" to "Alternative",
        "资料不足" to "Insufficient Data",
        "不建议" to "Not Recommended",
        "未列出" to "Unlisted",
        "择日失败，请重新筛选" to "Date selection failed, please try again",
        "喜欢每日黄历吗？" to "Enjoying Daily Almanac?",
        "我们坚持纯净无广告、本地历法离线秒开。如果每日黄历对您的生活有帮助，欢迎前往 Google Play 给我们点个五星好评，您的鼓励是我们持续打磨的最大动力！" to "Daily Almanac stays clean, ad-free, and instant offline. If it helps your daily planning, a 5-star rating on Google Play helps others discover it and keeps us improving!",
        "去 Google Play 评分" to "Rate on Google Play",
        "不再提示" to "Don't Ask Again",
        "稍后再说" to "Maybe Later",
        "新版本已下载完成，重启即可更新" to "Update downloaded — restart to apply",
        "立即重启" to "Restart",
        "立即更新" to "Update Now",
        "下载中…" to "Downloading…",
        "正在应用内下载更新…" to "Downloading update…",
        "应用内下载失败，将为您打开外部链接下载" to "In-app download failed, opening browser…",

        // Life Trajectory Screen
        "人生分析" to "Life Trajectory Analysis",
        "财运" to "Wealth",
        "官运" to "Career",
        "婚姻" to "Marriage",
        "桃花" to "Romance",
        "原局" to "Natal",
        "大运" to "Decade",
        "流年" to "Annual",
        "流月" to "Monthly",
        "出生八字怎么看" to "Natal Baseline",
        "这步大运怎么看" to "Decade Overview",
        "这一年怎么看" to "Annual Reading",
        "12个节气月" to "12 Solar-Term Months",
        "这个月怎么看" to "Monthly Reading",
        "取消计算" to "Cancel",
        "请选择一个主题。应用只计算你选中的财运、官运、婚姻或桃花，不会一次把全部人生走势都排出来。" to "Choose a focus topic above. Only the selected theme is computed across ages 20–60.",
        "点击曲线上的年龄进入该年；虚岁按立春干支年计算。" to "Tap any age on the curve to inspect that year (nominal age by Start of Spring).",
        "按大运查看" to "Browse by 10-Year Decade",
        "按年份查看" to "Browse by Year",
        "这步大运里的年份" to "Years in This Decade",
        "正在计算12个节气月…" to "Calculating 12 solar-term months…",
        "重新计算流月" to "Recalculate Months",
        "重点年和节气月来自命盘规则的应期判断，用于传统命理参考，不保证现实结果。" to "Key years and months reflect traditional Bazi timing rules for cultural reference only.",
        "选择测算内容" to "Choose Analysis Topic",
        "选择后只计算该主题的20—60岁走势、重点年和节气月。" to "Calculates age 20–60 trend, highlight years, and solar-term months for the chosen topic.",
        "较有利" to "Good",
        "一般" to "Neutral",
        "需留意" to "Watch",
        "先看哪年，再点进去看具体节气月。" to "Select a key year first, then drill into its solar-term months.",
        "节气月" to "Solar Months",
        "进财机会" to "Wealth Windows",
        "防破财" to "Expense Caution",
        "未找到进财条件同时到齐的重点年" to "No peak multi-factor wealth years detected in this span",
        "未找到明显破财高风险年" to "No high-volatility financial caution years detected",
        "职位发展机会" to "Career Growth Windows",
        "工作与职位压力" to "Workload & Role Pressure",
        "未找到职位发展条件集中的重点年" to "No concentrated career-breakthrough years detected",
        "未找到明显官运压力年" to "No sharp career-pressure years detected",
        "夫妻关系有利应期" to "Relationship Harmony Windows",
        "结婚应期" to "Marriage Timing Windows",
        "关系变化需留意" to "Relationship Adjustment Years",
        "未找到夫妻关系得到明显支持的重点年" to "No concentrated marital-support peak years detected",
        "未找到结婚信号集中的重点年" to "No concentrated marriage-timing peak years detected",
        "未找到关系压力明显的重点年" to "No high-friction relationship years detected",
        "正缘或社交桃花" to "Favorable Romance Windows",
        "复杂桃花" to "Tangled Romance Caution",
        "未找到流年直接带入的有利桃花年" to "No strong direct romance-star years detected",
        "未找到复杂桃花明显的重点年" to "No high-entanglement romance years detected",
        "收起命盘原因" to "Hide Chart Basis",
        "为什么这样判断" to "Why this timing?",
        "这段时间会换大运，前后情况不完全一样，下面可以分开看。" to "A Major Decade transition occurs within this year; inspect before and after separately below.",
        "可以留意" to "Opportunities to Watch",
        "要注意" to "Points of Caution",
        "收起原因" to "Hide Basis",
        "为什么这样说" to "See Chart Basis",
        "当前没有足够的具体线索，不作进一步判断。" to "No specific rule triggers in this period; baseline applies.",
        "收起这段时间的分析" to "Hide Segment Reading",
        "单独看这段时间的测算" to "View Segment Reading",
        "子水心理象" to "Zi-Water Sensitivity Note",
        "流年子水心理提醒" to "Annual Zi-Water Mindfulness",
        "收起命盘依据" to "Hide Natal Basis",
        "查看命盘依据" to "View Natal Basis",
        "出生月份对日主有生扶。" to "Birth month supports the Day Master.",
        "出生月份对日主的生扶不足。" to "Birth month provides limited direct support to the Day Master.",
        "地支里的根气有支撑。" to "Earthly Branches provide solid root support.",
        "地支里的根气支撑不足。" to "Earthly Branch roots are relatively light.",
        "天干也有帮助日主的力量。" to "Heavenly Stems also lend support to the Day Master.",
        "天干中帮助日主的力量偏少。" to "Supportive Stems on the surface are relatively few.",
        "分析失败" to "Analysis failed",
        "月度分析失败" to "Monthly analysis failed",

        // Nine Flying Stars (9 fixed values)
        "一白水贪狼" to "1 White Water · Tanlang",
        "二黑土巨门" to "2 Black Earth · Jumen",
        "三碧木禄存" to "3 Jade Wood · Lucun",
        "一白水天枢" to "1 White Water · Tianshu",
        "二黑土天璇" to "2 Black Earth · Tianxuan",
        "三碧木天玑" to "3 Jade Wood · Tianji",
        "四绿木天权" to "4 Green Wood · Tianquan",
        "五黄土玉衡" to "5 Yellow Earth · Yuheng",
        "六白金开阳" to "6 White Metal · Kaiyang",
        "七赤金摇光" to "7 Red Metal · Yaoguang",
        "八白土洞明" to "8 White Earth · Dongming",
        "九紫火隐元" to "9 Purple Fire · Yinyuan",
        "四绿木文曲" to "4 Green Wood · Wenqu",
        "五黄土廉贞" to "5 Yellow Earth · Lianzhen",
        "六白金武曲" to "6 White Metal · Wuqu",
        "七赤金破军" to "7 Red Metal · Pojun",
        "八白土左辅" to "8 White Earth · Zuofu",
        "九紫火右弼" to "9 Purple Fire · Youbi",

        // 22 Classical PengZu Hundred Taboos (10 Stems + 12 Branches)
        "甲不开仓财物耗散" to "Jia: Avoid opening granaries or major treasury withdrawals",
        "乙不栽植千株不长" to "Yi: Avoid major planting or transplanting",
        "丙不修灶必见灾殃" to "Bing: Avoid stove building or kitchen fire-work",
        "丁不剃头头必生疮" to "Ding: Avoid haircuts or scalp treatments",
        "戊不受田田主不祥" to "Wu: Avoid land transfers or property deeds",
        "己不破券二比并亡" to "Ji: Avoid breaking contracts or tearing agreements",
        "庚不经络织机虚张" to "Geng: Avoid starting new loom weaving or spinning",
        "辛不合酱主人不尝" to "Xin: Avoid fermenting sauces or brewing",
        "壬不泱水更难提防" to "Ren: Avoid releasing floodgates or major drainage",
        "壬不汲水更难提防" to "Ren: Avoid major water-drawing or canal release",
        "癸不词讼理弱敌强" to "Gui: Avoid initiating lawsuits or disputes",
        "子不问卜自惹祸殃" to "Zi: Avoid divination over anxious matters",
        "丑不冠带主不还乡" to "Chou: Avoid formal investiture or ceremonial attire",
        "寅不祭祀神鬼不尝" to "Yin: Avoid major sacrificial rites during this branch",
        "卯不穿井水泉不香" to "Mao: Avoid digging wells or tapping springs",
        "辰不哭泣必主重丧" to "Chen: Avoid loud mourning or grief gatherings",
        "巳不远行财物伏藏" to "Si: Avoid unguarded long-distance valuables transit",
        "午不苫盖屋主更张" to "Wu: Avoid re-thatching or reroofing",
        "未不服药毒气入肠" to "Wei: Avoid unprescribed potent remedies",
        "申不安床鬼祟入房" to "Shen: Avoid repositioning the master bed",
        "酉不会客醉坐颠狂" to "You: Avoid excessive banquet drinking",
        "戌不吃犬作怪上床" to "Xu: Keep diet clean and rest peacefully",
        "亥不嫁娶不利新郎" to "Hai: Avoid wedding ceremonies without careful selection",

        // Birth Profile & Election & Notifications
        "选择公历月份" to "Select Solar Month",
        "选择农历月份" to "Select Lunar Month",
        "选择公历日期" to "Select Solar Day",
        "选择农历日期" to "Select Lunar Day",
        "公历出生年份" to "Solar Birth Year",
        "农历出生年份" to "Lunar Birth Year",
        "当前择日使用北京时间" to "Date selection uses Beijing Time (UTC+8)",
        "请选择1900—2100年的日期" to "Please choose a date between 1900 and 2100",
        "日期范围须为1—366天，结束日期不能早于开始日期" to "Date range must be 1–366 days and end on or after start date",
        "结束时刻须晚于开始时刻" to "End time must be later than start time",
        "最多选择两个不同命盘" to "Select at most 2 different Bazi charts",
        "出生小时应为 0—23" to "Birth hour must be 0–23",
        "出生分钟应为 0—59" to "Birth minute must be 0–59",
        "结婚年份不能早于出生年份" to "Marriage year cannot be earlier than birth year",
        "只有已婚状态才能填写结婚年份" to "Marriage year applies only when Married is selected",

        // Encyclopedia Badges & Section Titles
        "每日冲煞" to "Daily Clash & Sha",
        "传统历法" to "Traditional Calendar",
        "天文历算" to "Astronomical Calendar",
        "节令体系" to "Solar-Term System",
        "二十八宿" to "28 Star Mansions",
        "建除十二神" to "12 Duty Officers",
        "黄黑道十二神" to "12 Ecliptic Deities",
        "择日辅参" to "Almanac Reference",
        "九宫飞星" to "Nine Flying Stars",
        "干支禄位" to "Stem Prosperity",
        "朔望月相" to "Lunar Phase",
        "元运周期" to "Cycle & Period",
        "胎神占方" to "Fetal God Direction",
        "神煞方位" to "Spirits & Directions",
        "干支民俗" to "Ganzhi Folk Verse",
        "二十四节气" to "24 Solar Terms",
        "节气物候" to "Solar Terms & Phenology",
        "十二时辰" to "12 Two-Hour Periods",
        "当日吉神" to "Daily Auspicious Spirit",
        "当日凶煞" to "Daily Caution Spirit",
        "命理基础" to "Bazi Fundamentals",
        "四柱十神" to "Ten Gods",
        "天干精解" to "Heavenly Stem",
        "地支精解" to "Earthly Branch",
        "支藏人元" to "Hidden Stems",
        "六十纳音" to "60 Na Yin",
        "旬空查法" to "Sexagenary Void",
        "命局格局" to "Chart Pattern",
        "命盘要项" to "Chart Attribute",

        // Bazi Patterns, Bone Weight, Strength & Election & DirectForecastEngine
        "建禄格" to "Prosperity Pattern (Jian Lu)",
        "月劫格" to "Monthly Peer Pattern (Yue Jie)",
        "阳刃格" to "Yang Blade Pattern (Yang Ren)",
        "羊刃格" to "Yang Blade Pattern (Yang Ren)",
        "正官格" to "Direct Officer Pattern",
        "七杀格" to "Seven Killings Pattern",
        "偏官格" to "Seven Killings Pattern",
        "正财格" to "Direct Wealth Pattern",
        "偏财格" to "Indirect Wealth Pattern",
        "正印格" to "Direct Resource Pattern",
        "偏印格" to "Indirect Resource Pattern",
        "食神格" to "Eating God Pattern",
        "伤官格" to "Hurting Officer Pattern",
        "无正八格" to "Non-Standard Pattern",
        "天干一气格" to "Pure Heavenly-Stem Pattern",
        "天元一气格" to "Pure Stem Pattern",
        "地支一气格" to "Pure Earthly-Branch Pattern",
        "三奇贵人格" to "Three-Wonders Pattern",
        "日贵格" to "Day-Nobleman Pattern",
        "禄元互换格" to "Mutual-Lu Pattern",
        "非从格（按正格扶抑）" to "Standard Chart (Non-Follow)",
        "生年" to "Birth Year",
        "生月" to "Birth Month",
        "生日" to "Birth Day",
        "生时" to "Birth Hour",
        "帮身" to "Supports Self",
        "生身" to "Nurtures Self",
        "泄身" to "Expresses Self",
        "耗身" to "Spends Strength",
        "克身" to "Controls Self",
        "不得令" to "Out of Season",
        "中和" to "Balanced",
        "强根" to "Strong Root",
        "弱根" to "Weak Root",
        "根气不足" to "Light Roots",
        "透干生扶不足" to "Limited Stem Support",
        "无需单向补偏" to "Already balanced",
        "补生扶力" to "Boost Resource/Peer",
        "增加克泄耗" to "Channel Output/Wealth",
        "闲神" to "Neutral",
        "忌神" to "Unfavorable",
        "偏忌" to "Caution",

        // Election reasons & rules
        "日、时均明确宜此事项，且时辰为黄道" to "Both Day & Hour explicitly favor this activity on an Ecliptic auspicious hour",
        "时辰为黑道，只列备选或按其他冲突排除" to "Dark-Path hour — listed only as alternative or excluded",
        "日表未列出此事项，未推断为宜" to "Not explicitly listed in daily suitability table",
        "时表未列出此事项，未推断为宜" to "Not explicitly listed in hourly suitability table",
        "当日事项为忌或命中统括忌项，不能由吉时抵消" to "Marked Avoid on the day level; cannot be overridden by an auspicious hour",
        "此时事项为忌或命中统括忌项" to "Marked Avoid during this 2-hour period",
        "候选日时冲所选命盘的年支或日支，不列为优先候选" to "Clashes with selected natal Year or Day Branch — downgraded from Preferred",
        "候选日时冲所选命盘的年支或日支，已按你的条件排除" to "Clashes with selected natal Year or Day Branch — excluded per filter",
        "所选命盘命中四击年或四击日，重大事项按个人规则排除" to "Matches personal Four-Strike caution — excluded for major activities",
        "所选命盘未命中年支、日支相冲" to "No Year or Day Branch clash with selected natal chart",
        "时刻口径" to "Time Basis",
        "时辰天神" to "Hourly Deity",
        "个人对照范围" to "Compatibility Scope",
        "个人四击日 / 刑四墓" to "Personal Four-Strike Rule",
        "四击" to "Four-Strike",

        // DirectForecastEngine titles & conclusions
        "进财机会较强" to "Strong Wealth Window",
        "发财机会较强" to "Strong Financial Opportunity",
        "进财机会较强月" to "Key Wealth Month",
        "防破财月" to "Expense-Caution Month",
        "有进有出，防破财" to "Mixed Cashflow · Guard Savings",
        "有进财机会，但也容易破财" to "Income Opportunity with Expense Risk",
        "有进财线索，但力度一般" to "Moderate Financial Activity",
        "有进财，但赚得较辛苦" to "Hard-Earned Gains",
        "有进账也易破财" to "Inflow Paired with Outflow",
        "有进账机会，也要防破财" to "Earning Window · Watch Expenses",
        "有进账，也要防破财" to "Active Income · Budget Carefully",
        "破财风险高" to "High Expense / Loss Caution",
        "财务容易有进有出" to "Fluctuating Cashflow",
        "本层没有直接引动财运" to "No direct financial trigger in this layer",
        "职位发展机会较强" to "Strong Career Advancement Window",
        "有职位机会，也伴随较大压力" to "Role Opportunity with High Responsibility",
        "工作与职位压力较高" to "Elevated Workload & Role Pressure",
        "工作事务增多，先稳住职责" to "Busy Workload · Steady Your Core Duties",
        "有工作发展线索，力度一般" to "Moderate Career Momentum",
        "本层没有直接引动官运" to "No direct career trigger in this layer",
        "适合结婚、订婚的重点窗口" to "Prime Marriage & Engagement Window",
        "结婚应期强，合冲同时出现" to "Strong Commitment Trigger with Adjustment",
        "夫妻关系大事被引动" to "Major Relationship Milestone Activated",
        "有谈婚论嫁信号，还需观察" to "Commitment Signals · Observe Stability",
        "关系会动，但不宜仓促结婚" to "Relationship Movement · Avoid Rushing",
        "有婚恋线索，尚未形成结婚窗口" to "Relationship Cues Without Peak Window",
        "本层未形成结婚应期" to "No direct marriage window in this layer",
        "已记录的结婚应期命中" to "Matches Recorded Marriage Year",
        "正缘倾向桃花" to "Supportive Romance Window",
        "社交桃花" to "Active Social & Romance Window",
        "桃花月" to "Romance-Active Month",
        "桃花被引动" to "Romance Star Activated",
        "没有新增桃花应期" to "No new direct romance trigger",
        "四桃花" to "Four Peach-Blossom Branches",
        "命盘虽可能有财星，但这个流年或流月没有形成明确应期，不列为发财或破财重点。" to "No major wealth or expense peak is triggered in this specific period.",
        "可以留意工作收入、项目回款或能力变现，但条件没有同时到齐，不列为明显发财期。" to "Steady work or project income may appear, though multi-factor peak conditions do not fully converge.",
        "财星被引动且日主有任财基础，适合主动争取收入、订单、回款和可落袋的机会。" to "Wealth stars are activated with solid Day Master capacity — good for pursuing orders, collections, and tangible income.",
        "食伤生财并且日主有承接能力，更适合靠专业能力、作品、业务或项目变现；落实合同与回款比冒险投机更重要。" to "Output-generates-Wealth with strong capacity — monetize skills, deliverables, and contracts rather than speculation.",
        "印比补足了承接财星的能力，工作收入、合作资源或已有业务更容易转成实际进账。" to "Resource and Peer stars reinforce your capacity to convert partnerships and ongoing work into realized income.",
        "当前财星得到喜用或运势环境支持，适合把明确机会转成实际收入。" to "Wealth stars receive favorable support — focus on converting concrete opportunities into net income.",
        "原本任财偏吃力，但当前印比已来帮身，财星又被透出或合动，因此不能只断破财：能有实际进账，同时要防投入大、回款慢或赚后又支出。" to "Support stars arrive alongside active Wealth: real inflows are possible, but watch heavy upfront costs or slow collections.",
        "有赚钱线索，但竞争、承接能力或财星受扰也同时出现；赚到后先守住，避免重仓、担保和冲动支出。" to "Income opportunities appear alongside competition or friction — lock in gains and avoid over-leveraging or guarantees.",
        "财星来了但日主承接偏吃力，容易为了赚钱扩大投入、透支精力或形成现金流压力。" to "Wealth stars appear while capacity is stretched — avoid over-expanding overhead or exhausting cashflow.",
        "比劫争财明显，容易遇到竞争、分利、借钱、人情支出或合伙账目问题；先把分账和回款写清楚。" to "Peer rivalry is prominent — clarify profit-sharing, terms, and receivables upfront and avoid casual lending.",
        "财星所在位置受冲刑害破，收入、项目或资金安排容易突然变化，宜留备用金。" to "Wealth positions face clash or friction — keep contingency reserves for unexpected budget shifts.",
        "财库被引动只代表钱财会动，不等于开库发财；要防大额支出、资金被占或错误投资。" to "A Wealth Vault is stirred, signaling capital movement — guard against major expenses or tied-up funds.",
        "当前财星带忌或上层财运环境有压力，宜保守安排支出、投资、借贷与担保。" to "Financial stars lean cautious — manage spending, investments, and credit conservatively.",
        "钱财事件会被带动，但有利条件不足，重点是控制支出和回款风险。" to "Financial matters are active without strong favorable backing — prioritize cost control and payment security.",
        "原局即使有官杀，这个流年或流月没有带来明确的职位应期，不列为升职或工作变动重点。" to "No distinct role transition or promotion peak is triggered in this specific period.",
        "官杀被引动且日主有承接条件，适合主动承担职责、参与竞聘或争取更明确的岗位。" to "Officer stars are activated with solid capacity — favorable for stepping into leadership, evaluations, or clearer scope.",
        "官印相生被当前时间层带动，较适合争取职位、职级、编制、资格认证或管理责任；实际结果仍要看现实考核。" to "Officer-Resource flow is triggered — favorable for credentials, formal rank, or management responsibility.",
        "七杀压力出现，但食伤也能制杀，更适合靠专业能力、业绩和解决难题来获得认可。" to "Output balances Seven-Killings pressure — solve hard problems and let tangible results earn recognition.",
        "当前官杀得到喜用或大运环境支持，职位与工作发展机会值得主动把握。" to "Career stars receive supportive backing — worth proactively pursuing growth opportunities.",
        "工作职责或职位方面有动静，但支持条件还没有集中到足以判断明显晋升的程度。" to "Work scope shows movement, though supportive factors are moderate rather than a sharp promotion peak.",
        "工作责任和职位机会被带动，但考核、规则摩擦或承压问题也同时存在；适合凭成果争取，先把职责、权限和条件说清楚。" to "Both role opportunities and KPI/process friction appear — clarify scope and authority while delivering results.",
        "官杀带来职责和考核，但日主承压条件不足，容易任务加重却未必同步得到职位收益。" to "Added duties and evaluations arrive under tight capacity — pace your workload carefully.",
        "伤官见官较明显，容易与上级、制度、流程或考核标准发生摩擦；表达意见时要留证据、讲方法。" to "Hurting-Officer meets Direct-Officer — communicate diplomatically with supervisors and document processes clearly.",
        "官杀所在位置受冲刑害破，岗位、团队、职责或管理关系可能变化，宜留备选方案。" to "Career pillars experience clash — team structure, reporting lines, or duties may shift; keep backup plans.",
        "当前官杀带忌或上层官运环境有压力，宜先稳住工作质量和规则关系，不宜只追求职位变化。" to "Career backdrop leans pressured — consolidate delivery quality and compliance before chasing role changes.",
        "官运主题虽被带动，但有利条件不足，先处理好任务、考核和与规则相关的事情。" to "Work matters are active without strong tailwinds — handle assignments and compliance steadily first.",
        "原局感情基础不等于这一年或这个月会结婚，当前没有新增层直接引动。" to "No new marriage or relationship transition trigger is added in this specific period.",
        "配偶星或夫妻宫被当前时间层引动，同时有喜用或上层运势支持，适合把稳定关系推进到订婚、领证或婚礼安排。" to "Spouse Star or Palace is favorably activated — supportive window for engagement, registration, or wedding plans.",
        "夫妻宫与配偶星同时被当前时间层引动，即使伴随冲扰，也不能用“不宜结婚”直接否决；它表示结婚、同居、分合或关系定性等大事容易落实，吉凶需另看关系质量。" to "Both Spouse Palace and Star are strongly activated — major relationship milestones or decisions tend to crystallize.",
        "你的资料已是已婚，这里不再提示首次结婚。夫妻宫或配偶星得到支持，适合推进家庭共同事项、改善关系或完成重要约定。" to "Married profile noted: Spouse stars receive support — good for shared family plans and deepening harmony.",
        "你的资料已是已婚，这里不再解读为首次结婚或订婚。合冲同时引动夫妻宫和配偶星，更像共同家庭决定、关系磨合或相处方式改变。" to "Married profile noted: Palace interactions point to joint family decisions or adjusting daily routines together.",
        "这一年夫妻宫与配偶星同时被引动，合冲并见表示关系大事落实伴随现实磨合；与你已填写的结婚年份一致。" to "Both Spouse Palace and Star were activated in this year, matching your recorded marriage year.",
        "关系确实被推动，但喜用支持或稳定条件没有同时到齐，适合沟通现实安排，不宜只凭感情热度定婚期。" to "Relationship momentum is present, though practical alignment still needs calm discussion before setting dates.",
        "配偶星或夫妻宫虽被引动，却同时受冲刑害破或不利条件影响；容易做出关系决定，但稳定条件不足。" to "Relationship stars are stirred alongside friction — avoid impulsive relationship decisions while emotions fluctuate.",
        "当前时间层带来了配偶星或关系线索，但夫妻宫、配偶星与支持条件没有形成完整组合。" to "Relationship cues appear, though full commitment conditions have not yet converged.",
        "当前没有由这个流年或流月直接带入子、午、卯、酉桃花。" to "No direct Peach-Blossom branch is introduced in this period.",
        "本层虽有感情线索，但不是流年或流月直接带入四桃花，不把它说成桃花应期。" to "Interpersonal cues exist, though not via a direct Peach-Blossom branch trigger.",

        // Complete Almanac & Bazi Encyclopedia Badges & Titles + Standalone UI Tokens
        "点击修改" to "Tap to edit",
        "调用我的出生资料" to "Use My Birth Profile",
        "提醒使用" to "Profile",
        "日主" to "Day Master",
        "婚姻：已婚" to "Marital Status: Married",
        "传统历注" to "Almanac Note",
        "出行纳吉" to "Lucky Directions",
        "大周期历法" to "9-Period Cycle",
        "天文历法" to "Astronomical Calendar",
        "天文星象" to "Star Mansions",
        "天文计量" to "Julian Day",
        "太阳黄经" to "Solar Longitude",
        "安胎民俗" to "Fetal Folk Custom",
        "宗教历法" to "Religious Calendar",
        "岁时冷暖" to "Seasonal Cycle",
        "干支古训" to "Ganzhi Maxim",
        "择日核心" to "12 Duty Officers",
        "朔望盈亏" to "Lunar Phase",
        "核心历法" to "Ganzhi Pillars",
        "紫白飞星" to "Flying Stars",
        "自然节律" to "72 Phenologies",
        "通书古诀" to "Classical Verse",
        "黄历释义" to "Almanac Guide",
        "中晚年趋向" to "Body Palace",
        "人际与暗耗提示" to "Caution Star",
        "传统民俗歌诀" to "Bone-Weight Verse",
        "传统纳音象法" to "60 Na Yin",
        "先天禀赋" to "Conception Pillar",
        "六甲空亡" to "Sexagenary Void",
        "命理释义" to "Bazi Guide",
        "命盘核心" to "Day Master",
        "子平格局" to "Ziping Pattern",
        "学术才华吉星" to "Academic Star",
        "宫位限运" to "Four Pillars",
        "强弱平衡" to "Chart Balance",
        "支内人元" to "Hidden Stems",
        "星命枢纽" to "Life Palace",
        "福禄根基" to "Prosperity Star",
        "第一贵人吉星" to "Nobleman Star",
        "二十八星宿值日歌诀" to "28 Star Mansion Daily Verse",
        "七十二物候" to "72 Seasonal Phenologies",
        "三伏与数九寒天" to "Dog Days & Nine-Cold Periods",
        "五大吉神方位" to "Lucky Spirit Directions",
        "十二生肖纪年" to "12 Chinese Zodiacs",
        "黄道十二星座" to "12 Zodiac Constellations",
        "干支历（四柱基础）" to "Sexagenary Ganzhi Pillars",
        "日禄（十干专禄）" to "Daily Stem Prosperity (Lu)",
        "儒略日（Julian Day）" to "Julian Day",
        "五鬼星位" to "Five Ghosts Position",
        "命宫（立命安身之所）" to "Life Palace (Ming Gong)",
        "身宫（后天践行之宫）" to "Body Palace (Shen Gong)",
        "胎元（受胎之月干支）" to "Fetal Origin (Tai Yuan)",
        "命盘专禄（禄神）" to "Natal Prosperity Star (Lu)",
        "天乙贵人（命中最吉之神）" to "Heavenly Nobleman",
        "袁天罡称骨歌民俗测算" to "Yuan Tiangang Bone-Weight Method",

        // Notifications
        "日历记事提醒" to "Calendar Note Reminder",
        "每日黄历提醒" to "Daily Almanac Reminder",
        "查看今日宜忌、吉时与日柱。" to "Check today's suitability, auspicious hours, and pillars.",
        "今日黄历已更新" to "Today's Almanac Is Ready",
        "今日个人四击提醒" to "Personal Four-Strike Caution",
        "方向旺财提醒" to "Wealth Direction Reminder",

        // Pro 3D Compass, Calibration, Measurement Records & Liji Ruler
        "3D罗盘" to "3D Compass",
        "立极尺" to "Liji Ruler",
        "测量记录" to "Records",
        "三合 · 三元 · 120分金 · 立极尺 · 磁场校验" to "San He · San Yuan · 120 Fenjin · Liji Ruler · Calibration",
        "综合罗盘" to "Comprehensive",
        "三合罗盘" to "San He",
        "三元罗盘" to "San Yuan",
        "120分金" to "120 Fenjin",
        "二十四山 · 八卦 · 今日神煞" to "24 Mountains · Bagua · Daily Deities",
        "正针 · 中针 · 缝针 · 十二长生" to "Earth/Human/Heaven Plates · 12 Life Stages",
        "先天八卦 · 六十四卦 · 三元九运" to "Pre-Heaven Bagua · 64 Hexagrams · 9 Periods",
        "百二十分金 · 旺相与孤虚空亡" to "120 Divisions · Auspicious vs Void Lines",
        "磁场正常" to "Magnetic Normal",
        "轻度干扰" to "Mild Interference",
        "强磁干扰" to "Strong Interference",
        "无磁力计" to "No Magnetometer",
        "当前地磁稳定（25–65 μT），测量结果可靠" to "Geomagnetic field is stable (25–65 μT); reading is reliable",
        "存在轻微磁干扰，建议远离铁器或做8字校准" to "Mild magnetic interference; step away from metal or calibrate in a figure-8",
        "磁场异常，请远离强磁/金属并按8字形缓慢晃动校准" to "Abnormal magnetic field; move away from magnets/metal and wave in a figure-8",
        "当前设备未检测到磁力计，已启用手动拨盘模式" to "No magnetometer detected; manual dial mode enabled",
        "传感器校验 ›" to "Sensors ›",
        "传感器检查与磁场校验" to "Sensor Check & Magnetic Calibration",
        "硬件传感器检测" to "Hardware Sensor Status",
        "旋转矢量传感器 (3D姿态融合)" to "Rotation Vector (3D Orientation)",
        "三轴磁力计 (地磁测向核心)" to "3-Axis Magnetometer (Heading Core)",
        "三轴加速度计 (水平倾角)" to "3-Axis Accelerometer (Tilt Level)",
        "三轴陀螺仪 (防抖平滑)" to "3-Axis Gyroscope (Stabilization)",
        "正常" to "OK",
        "不支持" to "Unsupported",
        "磁场校验步骤（8字校准法）" to "Magnetic Calibration (Figure-8 Motion)",
        "完成校验" to "Done",
        "存测量记录" to "Save Record",
        "去立极尺" to "Liji Ruler",
        "分享结果" to "Share",
        "保存测量记录" to "Save Measurement Record",
        "选择房屋场景" to "Property Type",
        "记录名称（选填，如：新房入户门）" to "Record title (optional, e.g. Front Door)",
        "备注说明（选填）" to "Notes (optional)",
        "暂无测量记录" to "No Measurement Records Yet",
        "在「3D罗盘」或「立极尺」测出坐向后点击「保存记录」，即可归档并随时分享复看。" to "Measure a sitting-facing heading in 3D Compass or Liji Ruler and tap Save Record to archive and share anytime.",
        "立极复看" to "Open in Liji",
        "分享" to "Share",
        "房屋类型与底图" to "Property Blueprint & Photo",
        "切回户型蓝图" to "Use Blueprint",
        "别墅" to "Villa",
        "商品房" to "Apartment",
        "仓库" to "Warehouse",
        "古风庭院" to "Courtyard",
        "小户型" to "Studio / Small",
        "清水房" to "Bare Shell",
        "拍照底图" to "Camera Photo",
        "相册底图" to "Gallery Photo",
        "同步罗盘" to "Sync Compass",
        "移动立极尺" to "Move Ruler",
        "移动底图" to "Move Photo",
        "同时移动" to "Move Both",
        "立极尺规则" to "Liji Ruler Ruleset",
        "八宅八卦尺" to "8-Mansion Bagua",
        "二十四山尺" to "24 Mountains",
        "三合水法尺" to "San He Water",
        "三元九宫尺" to "San Yuan 9-Grid",
        "120分金尺" to "120 Fenjin",
        "辅助线与配色" to "Guide Lines & Color",
        "十字线" to "Crosshair",
        "八方射线" to "8-Way Rays",
        "九宫格" to "9-Palace Grid",
        "全辅助线" to "All Guides",
        "朱砂红" to "Vermilion",
        "流金黄" to "Gold",
        "青玉绿" to "Jade",
        "天青蓝" to "Cyan",
        "玄墨黑" to "Ink Black",
        "罗盘角度微调" to "Compass Angle",
        "立极尺透明度" to "Ruler Opacity",
        "立极尺缩放" to "Ruler Scale",
        "保存记录" to "Save Record",
        "分享立极图" to "Share Liji PNG",
        "综合黑金盘" to "Obsidian 11-Ring",
        "三合黄金盘" to "San He Gold",
        "三元水晶盘" to "San Yuan Crystal",
        "120分金盘" to "120 Fenjin Pro",
        "古木纹盘" to "Rosewood",
        "11层专业罗盘 · 磁场校验 · 立极尺" to "11-Ring Luo Pan · Calibration · Liji Ruler",
        "校准" to "Calibrate",
        "传感器" to "Sensors",
        "去校准 ›" to "Calibrate ›",
        "专业磁场与手动校准" to "Magnetic & Manual Calibration",
        "归零重置" to "Reset",
        "8字磁场校准" to "Figure-8 Calibration",
        "手动校准数据" to "Manual Offset",
        "请按以上「∞」字方式立体翻滚手机" to "Wave your phone in a 3D figure-8 motion",
        "磁场校准已完成，硬铁/软铁偏置已自动写入" to "Calibration complete; hard/soft-iron bias saved",
        "实时磁场与硬铁偏置拟合" to "Live Magnetic Field & Hard-Iron Fit",
        "重新采集" to "Restart",
        "应用当前数据" to "Apply Now",
        "完成返回" to "Done",
        "传感器原始方位" to "Raw Heading",
        "手动修正偏角" to "Manual Offset",
        "校准后精准读数" to "Calibrated",
        "手动偏角 / 磁偏角补偿" to "Manual Heading / Declination Offset",
        "基准方位一键对正（实测校对）" to "One-Tap Reference Alignment",
        "已知真实度数 (0–360)" to "Known True Azimuth (0–360)",
        "一键校对" to "Align Now",
        "保存并返回罗盘" to "Save & Return",
        "传感器检测" to "Sensor Diagnostics",
        "自动" to "Auto",
        "手动" to "Manual",
        "锁定" to "Lock",
        "存记录" to "Save",
        "点击定位" to "Tap to align",
        "高精度" to "High Acc",
        "中精度" to "Med Acc",
        "低精度" to "Low Acc",
        "需校准" to "Calibrate",
        "周末休息" to "Weekend",
        "中国法定节假日" to "China Statutory Holidays",
        "法定放假" to "Statutory Holiday",
        "调休补班" to "Adjusted Workday",
        "哀悼纪念" to "Day of Remembrance",
        "休" to "Off",
        "班" to "Work",
    )

    fun localize(text: String, lang: ResolvedLanguage): String {
        if (text.isEmpty() || lang == ResolvedLanguage.ZH_HANS) return text
        if (lang == ResolvedLanguage.ZH_HANT) return ZhHantConverter.convert(text)
        return localizeEn(text)
    }

    /**
     * Translates system-generated chart labels ("我的命盘", "最近排盘", "1990-06-15 14:00 男")
     * while strictly preserving user-entered person names (e.g. "马小明", "金先生", "Alex")
     * so surnames are never corrupted by Bazi dictionary substitutions.
     */
    fun localizePersonLabel(label: String, lang: ResolvedLanguage): String {
        if (label.isEmpty() || lang == ResolvedLanguage.ZH_HANS) return label
        if (lang == ResolvedLanguage.ZH_HANT) return ZhHantConverter.convert(label)
        val clean = label.trim()
        EXACT_EN[clean]?.let { return it }
        if (clean.startsWith("我的命盘 · ")) {
            return "My Chart · ${clean.removePrefix("我的命盘 · ")}"
        }
        if (clean.startsWith("最近排盘 · ")) {
            return "Recent Chart · ${clean.removePrefix("最近排盘 · ")}"
        }
        Regex("""^(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2})\s+(男|女)$""").matchEntire(clean)?.let { m ->
            return "${m.groupValues[1]} ${if (m.groupValues[2] == "男") "Male" else "Female"}"
        }
        return label
    }

    fun localizeEn(text: String): String {
        if (text.isEmpty()) return text
        var hasCjk = false
        for (ch in text) {
            if (ch.code in 0x3400..0x9FFF) {
                hasCjk = true
                break
            }
        }
        if (!hasCjk) return text

        EXACT_EN[text]?.let { return it }
        EnDomainDictionaries.YIJI_TERMS[text]?.let { return it }
        EnDomainDictionaries.SOLAR_TERMS[text]?.let { return it }
        EnDomainDictionaries.ZODIACS[text]?.let { return it }
        EnDomainDictionaries.CONSTELLATIONS[text]?.let { return it }
        EnDomainDictionaries.TEN_GODS[text]?.let { return it }
        EnDomainDictionaries.TEN_GODS_SHORT[text]?.let { return it }
        EnDomainDictionaries.NA_YIN[text]?.let { return it }
        EnDomainDictionaries.TWELVE_DUTIES[text]?.let { return it }
        EnDomainDictionaries.TWELVE_DEITIES[text]?.let { return it }
        EnDomainDictionaries.LIU_YAO[text]?.let { return it }
        EnDomainDictionaries.MOON_PHASES[text]?.let { return it }
        EnDomainDictionaries.SHENSHA_NAMES[text]?.let { return it }
        EnDomainDictionaries.PHENOLOGIES[text]?.let { return it }
        EnDomainDictionaries.FESTIVALS_EN[text]?.let { return it }
        EnDomainDictionaries.DIRECTIONS[text]?.let { return it }
        EnDomainDictionaries.FIVE_ELEMENTS[text]?.let { return it }
        EnDomainDictionaries.EVENT_HEADLINES[text]?.let { return it }
        EnDomainDictionaries.EVENT_RULE_TEXTS[text]?.let { return it }
        if (text.length == 2) {
            val p = EnDomainDictionaries.pillarEn(text)
            if (p != text) return p
        }

        if (text.length <= 120) {
            enCache[text]?.let { return it }
        }

        val translated = translateDynamicEn(text)
        if (text.length <= 120 && enCache.size < 4096) {
            enCache[text] = translated
        }
        return translated
    }

    private fun translateDynamicEn(raw: String): String {
        val s = raw.trim()

        if (s.startsWith("道教 · ")) {
            return "Taoist · ${EnDomainDictionaries.festivalEn(s.removePrefix("道教 · "))}"
        }
        if (s.startsWith("佛教 · ")) {
            return "Buddhist · ${EnDomainDictionaries.festivalEn(s.removePrefix("佛教 · "))}"
        }



        // 0b. Mansion verses, Daily Lu, Seasonal Periods, Fetal Gods, Hourly Clash descriptions
        if (s.length >= 20 && EnDomainDictionaries.MANSION_VERSE_PREFIX_EN.containsKey(s.substring(0, 2))) {
            return EnDomainDictionaries.mansionVerseEn(s)
        }
        if (s.contains("命互禄") || s.contains("命进禄")) {
            return EnDomainDictionaries.dayLuEn(s)
        }
        if (Regex("""^(初伏|中伏|末伏|[一二三四五六七八九]九)第\d+天$""").matches(s)) {
            return EnDomainDictionaries.seasonalPeriodEn(s)
        }
        if (s.startsWith("占") || Regex("""^[厨灶房床仓库碓磨大门户窗厕炉栖堂]{2,}(?:\s+(?:房内|外|内).+)?$""").matches(s)) {
            return EnDomainDictionaries.fetalGodEn(s)
        }
        Regex("""^\(([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])\)(.)$""").matchEntire(s)?.let { m ->
            val p = EnDomainDictionaries.pillarEn(m.groupValues[1])
            val z = EnDomainDictionaries.ZODIACS[m.groupValues[2]] ?: m.groupValues[2]
            return "Clash $p ($z)"
        }

        // 1. Common formatted dates & weekdays
        // BirthProfile month/day labels & BoneWeight & Bazi dynamic lines
        Regex("""^(\d{1,2})月$""").matchEntire(s)?.let { m ->
            val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            return months.getOrElse(m.groupValues[1].toInt() - 1) { "Month ${m.groupValues[1]}" }
        }
        Regex("""^(\d{1,2})日$""").matchEntire(s)?.let { m ->
            return "Day ${m.groupValues[1]}"
        }
        Regex("""^([0-9.]+)钱$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} mace"
        }
        Regex("""^(?:(\d+)年)?(?:(\d+)个月)?(?:(\d+)天)?(?:(\d+)小时)?(?:(\d+)分)?$""").matchEntire(s)?.let { m ->
            if (m.groupValues.drop(1).any { it.isNotEmpty() }) {
                return buildList {
                    if (m.groupValues[1].isNotEmpty()) add("${m.groupValues[1]}y")
                    if (m.groupValues[2].isNotEmpty()) add("${m.groupValues[2]}m")
                    if (m.groupValues[3].isNotEmpty()) add("${m.groupValues[3]}d")
                    if (m.groupValues[4].isNotEmpty()) add("${m.groupValues[4]}h")
                    if (m.groupValues[5].isNotEmpty()) add("${m.groupValues[5]}min")
                }.joinToString(" ")
            }
        }
        if (s.length >= 24 && s.contains("，") && s.endsWith("。") && (s.contains("此命") || s.contains("此格") || s.contains("衣禄") || s.contains("福禄") || s.contains("早年") || s.contains("初年") || s.contains("平生") || s.contains("一世") || s.contains("一生"))) {
            return "Classical Yuan Tiangang Bone-Weight verse reflecting traditional symbolic life rhythm; treat as cultural folklore alongside personal effort and choices."
        }
        Regex("""^(\d+)—(\d+)虚岁$""").matchEntire(s)?.let { m ->
            return "Ages ${m.groupValues[1]}–${m.groupValues[2]}"
        }
        Regex("""^查看(\d+)—(\d+)虚岁$""").matchEntire(s)?.let { m ->
            return "Ages ${m.groupValues[1]}–${m.groupValues[2]}"
        }
        Regex("""^(\d+)虚岁$""").matchEntire(s)?.let { m ->
            return "Age ${m.groupValues[1]}"
        }
        Regex("""^(财运|官运|婚姻|桃花)走势$""").matchEntire(s)?.let { m ->
            return "${localizeEn(m.groupValues[1])} Trend"
        }
        Regex("""^(财运|官运|婚姻|桃花)基础$""").matchEntire(s)?.let { m ->
            return "${localizeEn(m.groupValues[1])} Baseline"
        }
        Regex("""^查看\s*(\d{4})\s*年全部12个节气月$""").matchEntire(s)?.let { m ->
            return "View All 12 Solar Months of ${m.groupValues[1]}"
        }
        Regex("""^正在查\s*(\d{4})\s*年(.+)的具体节气月…$""").matchEntire(s)?.let { m ->
            return "Scanning ${m.groupValues[1]} ${localizeEn(m.groupValues[2])} solar months…"
        }
        Regex("""^这一年具体看哪些(.+)月份$""").matchEntire(s)?.let { m ->
            return "Key ${localizeEn(m.groupValues[1])} Months This Year"
        }
        Regex("""^这一层没有形成(.+)重点应期。$""").matchEntire(s)?.let { m ->
            return "No concentrated ${localizeEn(m.groupValues[1])} peak triggered in this layer."
        }

        Regex("""^(\d{4})年\s*(\d{1,2})月\s*(\d{1,2})日(?:\s+(星期.|周.))?$""").matchEntire(s)?.let { m ->
            val d = runCatching { LocalDate.of(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt()) }.getOrNull()
            if (d != null) {
                val pattern = if (m.groupValues[4].isNotEmpty()) "EEE, MMM d, yyyy" else "MMM d, yyyy"
                return d.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
            }
        }
        Regex("""^(\d{4})年\s*(\d{1,2})月$""").matchEntire(s)?.let { m ->
            val ym = runCatching { YearMonth.of(m.groupValues[1].toInt(), m.groupValues[2].toInt()) }.getOrNull()
            if (ym != null) return ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
        }
        Regex("""^(\d{1,2})月\s*(\d{1,2})日(?:\s+(星期.|周.|[一二三四五六日]))?$""").matchEntire(s)?.let { m ->
            val monthNames = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            val mn = monthNames.getOrElse(m.groupValues[1].toInt() - 1) { "M${m.groupValues[1]}" }
            val wd = m.groupValues[3].takeIf { it.isNotEmpty() }?.let { " · ${weekdayEn(it)}" }.orEmpty()
            return "$mn ${m.groupValues[2]}$wd"
        }
        Regex("""^(\d{1,2})月\n(\d{1,2})日$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]}/${m.groupValues[2]}"
        }
        Regex("""^(星期|周)([一二三四五六日天])$""").matchEntire(s)?.let { m ->
            return if (m.groupValues[1] == "星期") weekdayFullEn(m.groupValues[2]) else weekdayEn(m.groupValues[2])
        }

        // 2. Lunar date strings (e.g. "农历 七月廿三", "正月初一", "闰二月十五")
        if (s.startsWith("农历 ") || s.startsWith("农历")) {
            val rest = s.removePrefix("农历").trim()
            val parsed = lunarTextToEn(rest)
            if (parsed != null) return "Lunar $parsed"
        }
        lunarTextToEn(s)?.let { return it }

        // 3. Pillars & Zodiacs (e.g. "丙午年（生肖马）", "丙申月", "辛巳日", "庚寅时", "09:00–10:59｜庚寅时")
        Regex("""^([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])年（生肖(.)）$""").matchEntire(s)?.let { m ->
            return "${EnDomainDictionaries.pillarEn(m.groupValues[1])} (${EnDomainDictionaries.ZODIACS[m.groupValues[2]] ?: m.groupValues[2]})"
        }
        Regex("""^([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])([年月日时])$""").matchEntire(s)?.let { m ->
            val unit = when (m.groupValues[2]) {
                "年" -> "Year"
                "月" -> "Month"
                "日" -> "Day"
                else -> "Hour"
            }
            return "${EnDomainDictionaries.pillarEn(m.groupValues[1])} $unit"
        }
        Regex("""^([子丑寅卯辰巳午未申酉戌亥])时$""").matchEntire(s)?.let { m ->
            val b = m.groupValues[1]
            return "${EnDomainDictionaries.BRANCHES[b] ?: b} Hour"
        }
        Regex("""^([0-9:–\-]+)[｜|\s]+([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])时$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} · ${EnDomainDictionaries.pillarEn(m.groupValues[2])} Hour"
        }
        Regex("""^([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])年\s*·\s*([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])月\s*·\s*([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])日$""").matchEntire(s)?.let { m ->
            return "${EnDomainDictionaries.pillarEn(m.groupValues[1])} Yr · ${EnDomainDictionaries.pillarEn(m.groupValues[2])} Mo · ${EnDomainDictionaries.pillarEn(m.groupValues[3])} Day"
        }
        if (Regex("""^[甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥](?:\s+[甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])+$""").matches(s)) {
            return s.trim().split(Regex("""\s+""")).joinToString(" ") { EnDomainDictionaries.pillarEn(it) }
        }

        // 4. Clash, Sha, Lucky Directions, Solar Terms with timestamp, Deities, Star Mansion
        Regex("""^冲(.)$""").matchEntire(s)?.let { m ->
            val target = m.groupValues[1]
            val en = EnDomainDictionaries.ZODIACS[target] ?: EnDomainDictionaries.BRANCHES[target] ?: target
            return "Clash $en"
        }
        Regex("""^煞(.+)$""").matchEntire(s)?.let { m ->
            val dir = EnDomainDictionaries.DIRECTIONS[m.groupValues[1]] ?: m.groupValues[1]
            return "Sha $dir"
        }
        Regex("""^(喜神|财神|福神)([^\s·；、|｜]+)$""").matchEntire(s)?.let { m ->
            val god = when (m.groupValues[1]) {
                "喜神" -> "Joy"
                "财神" -> "Wealth"
                else -> "Fortune"
            }
            val dir = EnDomainDictionaries.DIRECTIONS[m.groupValues[2]] ?: m.groupValues[2]
            return "$god: $dir"
        }
        Regex("""^([^\s（(]+)（(\d{4}-\d{2}-\d{2}[^）)]*)）$""").matchEntire(s)?.let { m ->
            val term = EnDomainDictionaries.SOLAR_TERMS[m.groupValues[1]] ?: m.groupValues[1]
            return "$term (${m.groupValues[2]})"
        }
        Regex("""^(.+)（(黄道|黑道)）(吉|凶)$""").matchEntire(s)?.let { m ->
            val deity = EnDomainDictionaries.TWELVE_DEITIES[m.groupValues[1]] ?: m.groupValues[1]
            val path = if (m.groupValues[2] == "黄道") "Ecliptic" else "Dark Path"
            val luck = if (m.groupValues[3] == "吉") "Auspicious" else "Avoid"
            return "$deity ($path) · $luck"
        }
        Regex("""^(.)(.)（(吉|凶|平)）$""").matchEntire(s)?.let { m ->
            val xiu = EnDomainDictionaries.STAR_MANSIONS[m.groupValues[1]] ?: m.groupValues[1]
            val luck = when (m.groupValues[3]) { "吉" -> "Good"; "凶" -> "Avoid"; else -> "Neutral" }
            return "$xiu · $luck"
        }
        Regex("""^(上元|中元|下元)([一二三四五六七八九])运$""").matchEntire(s)?.let { m ->
            val cycle = when (m.groupValues[1]) { "上元" -> "Upper Cycle"; "中元" -> "Middle Cycle"; else -> "Lower Cycle" }
            val num = "一二三四五六七八九".indexOf(m.groupValues[2][0]) + 1
            return "$cycle · Period $num"
        }
        Regex("""^(\d{4})年([^\s·；、|｜]+)月([^\s·；、|｜]+)$""").matchEntire(s)?.let { m ->
            val md = lunarTextToEn("${m.groupValues[2]}月${m.groupValues[3]}") ?: "${m.groupValues[2]}/${m.groupValues[3]}"
            return "Year ${m.groupValues[1]}, $md"
        }

        // 5. Home / Settings / Bazi / Election / Life / Cloud / Ledger dynamic templates
        if (s.endsWith("，今天也从容安排")) {
            val name = s.removeSuffix("，今天也从容安排")
            return "$name, plan today with clarity"
        }
        if (s.startsWith("发现新版本 ")) return "New Version ${s.removePrefix("发现新版本 ")}"
        if (s.startsWith("广告 · ")) return "Ad · ${s.removePrefix("广告 · ")}"
        if (s.endsWith(" · 广告")) return "${s.removeSuffix(" · 广告")} · Sponsored"
        if (s.startsWith("账号：")) return "Account: ${s.removePrefix("账号：")}"
        Regex("""^请输入\s*(\d+)\s*位数字密码解锁$""").matchEntire(s)?.let { m ->
            return "Enter ${m.groupValues[1]}-digit PIN to unlock"
        }
        Regex("""^已在桌面添加\s*(\d+)\s*个小组件\s*·\s*自动同步今日黄历$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} widget(s) on Home Screen · Syncs daily almanac"
        }
        Regex("""^请等待\s*(\d+)\s*秒后重试$""").matchEntire(s)?.let { m ->
            return "Try again in ${m.groupValues[1]}s"
        }
        Regex("""^(?:📌\s*)?当日有\s*(\d+)\s*条待办记事$""").matchEntire(s)?.let { m ->
            val prefix = if (s.startsWith("📌")) "📌 " else ""
            return "$prefix${m.groupValues[1]} pending note(s) on this day"
        }
        Regex("""^添加「(.+)」到桌面$""").matchEntire(s)?.let { m ->
            return "Add ${localizeEn(m.groupValues[1])} to Home Screen"
        }
        Regex("""^(\d{2}\.\d{2})\s+(周.|星期.)$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} ${localizeEn(m.groupValues[2])}"
        }
        if (s.startsWith("密码提示：")) return "Hint: ${s.removePrefix("密码提示：")}"
        if (s.startsWith("默认：")) return "Default: ${localizeEn(s.removePrefix("默认："))}"
        Regex("""^(\d+)\s*份$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} saved"
        }
        Regex("""^(\d+)\s*条$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} saved"
        }
        Regex("""^(\d+)\s*台$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} device(s)"
        }
        Regex("""^已添(\d+)$""").matchEntire(s)?.let { m ->
            return "Added ${m.groupValues[1]}"
        }
        Regex("""^已在桌面添加\s*(\d+)\s*个小组件\s*·\s*切换配色将实时生效$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} widget(s) on Home Screen · Theme updates live"
        }
        if (s.startsWith("算式合计：")) return "Total: ${s.removePrefix("算式合计：")}"
        if (s.startsWith("账户互转：")) return "Transfers: ${s.removePrefix("账户互转：")}"
        if (s.startsWith("期初：")) return "Opening: ${s.removePrefix("期初：")}"
        if (s.startsWith("往来：")) return "Party: ${s.removePrefix("往来：")}"
        if (s.startsWith("单号:")) return "Ref:${s.removePrefix("单号:")}"
        if (s.startsWith("单号：")) return "Ref: ${s.removePrefix("单号：")}"
        if (s.startsWith("已自动识别并填入：")) {
            val inner = s.removePrefix("已自动识别并填入：").removeSuffix("（照片仅存本机）")
            val mapped = inner.split("、").joinToString(", ") { part ->
                when (part) {
                    "金额" -> "Amount"
                    "单号" -> "Voucher No."
                    "日期" -> "Date"
                    "往来商户" -> "Merchant"
                    "分类" -> "Category"
                    else -> localizeEn(part)
                }
            }
            return "Auto-filled: $mapped (photo saved locally only)"
        }
        if (s.startsWith("结余 ")) return "Bal ${s.removePrefix("结余 ")}"
        if (s.startsWith("流入 ")) return s.replace("流入 ", "In ").replace("流出 ", "Out ")
        Regex("""^设置「(.+)」期初余额$""").matchEntire(s)?.let { m ->
            return "Opening Balance · ${localizeEn(m.groupValues[1])}"
        }
        Regex("""^待核销挂账\s*(\d+)\s*笔\s*›$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} unsettled item(s) ›"
        }
        Regex("""^应收应付\s*\((\d+)\)$""").matchEntire(s)?.let { m ->
            return "Receivables (${m.groupValues[1]})"
        }
        Regex("""^(\d+)笔$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} tx"
        }
        Regex("""^共\s*(\d+)\s*笔\s*·\s*收\s*(.+?)\s+支\s*(.+)$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} tx · In ${m.groupValues[2].trim()} · Out ${m.groupValues[3].trim()}"
        }
        if (s.contains(" → ") && !s.contains("点击")) {
            return s.split(" → ").joinToString(" → ") { localizeEn(it.trim()) }
        }
        if (s.startsWith("剩余 ")) return "Left ${s.removePrefix("剩余 ")}"
        if (s.startsWith("超支 ")) return "Over ${s.removePrefix("超支 ")}"
        if (s.startsWith("已按分类筛选：")) return "Category: ${localizeEn(s.removePrefix("已按分类筛选："))}"
        Regex("""^(\d+)天后$""").matchEntire(s)?.let { m ->
            return "In ${m.groupValues[1]}d"
        }
        Regex("""^(\d+)周$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} wk"
        }
        Regex("""^每月(\d{1,2})日$""").matchEntire(s)?.let { m ->
            return "Monthly on Day ${m.groupValues[1]}"
        }
        Regex("""^每周([一二三四五六日])$""").matchEntire(s)?.let { m ->
            return "Every ${weekdayFullEn(m.groupValues[1])}"
        }
        Regex("""^每年(\d{1,2})月(\d{1,2})日$""").matchEntire(s)?.let { m ->
            return "Yearly on ${localizeEn("${m.groupValues[1]}月${m.groupValues[2]}日")}"
        }
        if (s.startsWith("周期记事 · ")) {
            return "Series · ${localizeEn(s.removePrefix("周期记事 · "))}"
        }
        if (s.startsWith("已添加 ")) {
            return "Added ${s.removePrefix("已添加 ")}"
        }
        if (s.startsWith("下一期：")) {
            return "Next: ${s.removePrefix("下一期：")}"
        }
        Regex("""^共\s*(\d+)\s*期\s*·\s*待完成\s*(\d+)\s*期$""").matchEntire(s)?.let { m ->
            return "Total ${m.groupValues[1]} · Pending ${m.groupValues[2]}"
        }
        Regex("""^📌\s*当日有\s*(\d+)\s*条待办记事$""").matchEntire(s)?.let { m ->
            return "📌 ${m.groupValues[1]} pending note(s) on this day"
        }
        Regex("""^将按「(.+)」自动生成\s*(\d+)\s*条记事（(.+)\s*至\s*(.+)）$""").matchEntire(s)?.let { m ->
            return "Will create ${m.groupValues[2]} notes (${localizeEn(m.groupValues[1])}: ${m.groupValues[3]} to ${m.groupValues[4]})"
        }
        if (s.startsWith("提醒 ") && !s.startsWith("提醒时间") && !s.startsWith("提醒使用")) {
            return "Alert ${s.removePrefix("提醒 ").trim()}"
        }
        if (s.startsWith("#") && s.length > 1) {
            val tagBody = s.substring(1)
            val mapped = EXACT_EN[tagBody] ?: EnDomainDictionaries.YIJI_TERMS[tagBody] ?: tagBody
            return "#$mapped"
        }
        val firstSpace = s.indexOf(' ')
        if (firstSpace in 1..4 && s.substring(0, firstSpace).none { it.code in 0x3400..0x9FFF || it.isLetterOrDigit() }) {
            return "${s.substring(0, firstSpace)} ${localizeEn(s.substring(firstSpace + 1).trim())}"
        }
        if (s.startsWith("最近备份：")) return "Last backup: ${s.removePrefix("最近备份：").replace("暂无", "None")}"
        if (s.startsWith("请求失败（") && s.endsWith("）")) return "Request failed (${s.removePrefix("请求失败（").removeSuffix("）")})"
        if (s.startsWith("提醒时间")) return "Reminder  ${s.removePrefix("提醒时间").trim()}"
        if (s.startsWith("提醒使用 · ")) return "Profile: ${localizePersonLabel(s.removePrefix("提醒使用 · "), ResolvedLanguage.EN)}"
        if (s.startsWith("调用我的出生资料 · ")) return "Use My Birth Profile · ${s.removePrefix("调用我的出生资料 · ")}"
        if (s.startsWith("日主 · ")) return "Day Master · ${EnDomainDictionaries.pillarEn(s.removePrefix("日主 · "))}"
        if (s.startsWith("婚姻：已婚 · ")) {
            val yr = s.removePrefix("婚姻：已婚 · ").removeSuffix("年结婚")
            return "Marital Status: Married ($yr)"
        }
        if (s.startsWith("我的择日收藏 · ")) return "Saved Slots · ${s.removePrefix("我的择日收藏 · ")}"
        if (s.startsWith("已有") && s.endsWith("条记事")) {
            val cnt = s.removePrefix("已有").removeSuffix("条记事")
            return "$cnt note(s)"
        }
        if (s.startsWith("明细 · ") && s.endsWith("笔")) {
            val cnt = s.removePrefix("明细 · ").removeSuffix("笔")
            return "Entries · $cnt"
        }
        Regex("""^(\d{4})年第([1-4])季度$""").matchEntire(s)?.let { m ->
            return "Q${m.groupValues[2]} ${m.groupValues[1]}"
        }
        Regex("""^(\d{4})年$""").matchEntire(s)?.let { m ->
            return m.groupValues[1]
        }
        Regex("""^(\d+)天$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]}d"
        }
        Regex("""^(\d+)两(\d+)钱$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]}.${m.groupValues[2]} tael"
        }
        Regex("""^(\d+)岁$""").matchEntire(s)?.let { m ->
            return "Age ${m.groupValues[1]}"
        }
        Regex("""^(\d+)岁\n(\d{4})$""").matchEntire(s)?.let { m ->
            return "Age ${m.groupValues[1]}\n${m.groupValues[2]}"
        }
        Regex("""^“(.+)”是什么意思$""").matchEntire(s)?.let { m ->
            return "What does \"${EnDomainDictionaries.yijiEn(m.groupValues[1])}\" mean?"
        }
        if (s.startsWith("今日判定：")) {
            val v = s.removePrefix("今日判定：")
            return "Today's Verdict: ${localizeEn(v)}"
        }
        if (s.startsWith("规则依据：")) {
            return "Rule Basis: ${phraseSubstituteEn(s.removePrefix("规则依据："))}"
        }
        if (s.startsWith("命中依据：")) {
            return "Matched Basis: ${phraseSubstituteEn(s.removePrefix("命中依据："))}"
        }
        if (s.startsWith("依据：")) {
            return "Basis: ${phraseSubstituteEn(s.removePrefix("依据："))}"
        }
        if (s.startsWith("对应命盘：")) {
            return "Chart Reference: ${phraseSubstituteEn(s.removePrefix("对应命盘："))}"
        }
        if (s.startsWith("时辰冲煞：")) {
            val parts = s.removePrefix("时辰冲煞：").split("·").map { localizeEn(it.trim()) }
            return "Hourly Clash & Sha: ${parts.joinToString(" · ")}"
        }
        Regex("""^今日命中\s*(\d+)\s*个时辰，点击吉神查看依据$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} auspicious hour(s) matched today · Tap any spirit for basis"
        }

        Regex("""^记录(.+)的一笔$""").matchEntire(s)?.let { m ->
            return "Add Entry · ${localizeEn(m.groupValues[1])}"
        }
        if (s.startsWith("记录一笔 · ")) {
            return "Add Entry · ${localizeEn(s.removePrefix("记录一笔 · "))}"
        }
        Regex("""^(\d{1,2}月\d{1,2}日)—(\d{1,2}月\d{1,2}日)$""").matchEntire(s)?.let { m ->
            return "${localizeEn(m.groupValues[1])} – ${localizeEn(m.groupValues[2])}"
        }
        Regex("""^(公历|农历)\s+(\d{4})年(.+)$""").matchEntire(s)?.let { m ->
            val cal = if (m.groupValues[1] == "公历") "Solar" else "Lunar"
            val yr = m.groupValues[2]
            val rest = m.groupValues[3]
            Regex("""^(\d{1,2})月(\d{1,2})日$""").matchEntire(rest)?.let { sm ->
                return "$cal $yr-${sm.groupValues[1].padStart(2, '0')}-${sm.groupValues[2].padStart(2, '0')}"
            }
            val lEn = lunarTextToEn(rest) ?: rest
            return "$cal $yr, $lEn"
        }
        Regex("""^(\d{2}:\d{2})\s*·\s*(男|女)\s*·\s*北京时间$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} · ${if (m.groupValues[2] == "男") "Male" else "Female"} · Beijing Time"
        }
        Regex("""^优先\s*(\d+)\s*天\s*·\s*备选\s*(\d+)\s*天\s*·\s*扫描\s*(\d+)\s*天$""").matchEntire(s)?.let { m ->
            return "Preferred ${m.groupValues[1]}d · Alternative ${m.groupValues[2]}d · Scanned ${m.groupValues[3]}d"
        }
        if (s.startsWith("次日")) {
            return "Next day ${s.removePrefix("次日")}"
        }
        if (s.startsWith("规则版本 ")) {
            return "Rule v${s.removePrefix("规则版本 ")}"
        }
        if (s.startsWith("已选：")) {
            val chosen = s.removePrefix("已选：").trim()
            return "Selected: ${localizeEn(chosen)}"
        }
        Regex("""^(\d{2}:\d{2}—\d{2}:\d{2})\s+([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])时$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]}  ${EnDomainDictionaries.pillarEn(m.groupValues[2])} Hour"
        }
        if (s.startsWith("对应传统黄历宜忌词：")) {
            val term = s.removePrefix("对应传统黄历宜忌词：").trim()
            return "Matched Classical Almanac Term: ${EnDomainDictionaries.yijiEn(term)}"
        }
        Regex("""^([^、；\n]+?)\s*·\s*(\d{4}-\d{2}-\d{2})$""").matchEntire(s)?.let { m ->
            return "${localizePersonLabel(m.groupValues[1].trim(), ResolvedLanguage.EN)} · ${m.groupValues[2]}"
        }
        if (s.startsWith("方向旺财 · ")) {
            val rest = s.removePrefix("方向旺财 · ")
            Regex("""^([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])\s*向(.+)$""").matchEntire(rest)?.let { m ->
                val p = EnDomainDictionaries.pillarEn(m.groupValues[1])
                val dir = EnDomainDictionaries.DIRECTIONS[m.groupValues[2]] ?: m.groupValues[2]
                return "Wealth Direction · $p → $dir"
            }
        }
        Regex("""^用(.+)\s*·\s*喜(.+)$""").matchEntire(s)?.let { m ->
            return "Useful: ${localizeEn(m.groupValues[1].trim())} · Favorable: ${localizeEn(m.groupValues[2].trim())}"
        }
        Regex("""^首取(.+)\s*·\s*次取(.+)\s*·\s*再取(.+)$""").matchEntire(s)?.let { m ->
            return "1st: ${EnDomainDictionaries.pillarEn(m.groupValues[1].trim())} · 2nd: ${EnDomainDictionaries.pillarEn(m.groupValues[2].trim())} · 3rd: ${EnDomainDictionaries.pillarEn(m.groupValues[3].trim())}"
        }

        // 5b. Bazi technical & pattern & interaction strings
        Regex("""^(\d{4})年结婚$""").matchEntire(s)?.let { m ->
            return "Married ${m.groupValues[1]}"
        }
        Regex("""^优先(.+)属性，系统建议\s*(\d+)\s*件$""").matchEntire(s)?.let { m ->
            return "Prioritize ${localizeEn(m.groupValues[1].trim())} · Suggested: ${m.groupValues[2]}"
        }
        Regex("""^当前不建议为了凑分继续增加(.+)属性$""").matchEntire(s)?.let { m ->
            return "No extra ${localizeEn(m.groupValues[1].trim())} items needed right now"
        }
        Regex("""^已重算：原局\s*(\d+)分\s*→\s*当前\s*(\d+)分，(.+)。$""").matchEntire(s)?.let { m ->
            return "Recalculated: Natal ${m.groupValues[1]} pts → Current ${m.groupValues[2]} pts (${localizeEn(m.groupValues[3].trim())})."
        }
        Regex("""^(\d{4})年\s*([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])：(.+)$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} ${EnDomainDictionaries.pillarEn(m.groupValues[2])}: ${localizeEn(m.groupValues[3].trim())}"
        }
        Regex("""^(上升|下降)\s*(\d+)\s*分$""").matchEntire(s)?.let { m ->
            return "${if (m.groupValues[1] == "上升") "Up" else "Down"} ${m.groupValues[2]} pts"
        }
        Regex("""^(\d+)\s*分$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} pts"
        }
        Regex("""^(\d+)分\s*/\s*100\s*·\s*(.+)$""").matchEntire(s)?.let { m ->
            return "${m.groupValues[1]} / 100 · ${localizeEn(m.groupValues[2].trim())}"
        }

        // Compound strings joined by separators (" · ", "；", "、", "｜", "\n") AFTER explicit templates!
        for (sep in listOf("\n", " · ", "；", "、", "｜")) {
            if (s.contains(sep)) {
                val parts = s.split(sep).map { localizeEn(it.trim()) }
                val outSep = when (sep) {
                    "\n" -> "\n"
                    "；" -> "; "
                    "、" -> ", "
                    "｜" -> " · "
                    else -> " · "
                }
                return parts.joinToString(outSep)
            }
        }

        val festTry = EnDomainDictionaries.festivalEn(s)
        if (festTry != s) return festTry

        // 6. General phrase-level substitution fallback for analytical / classical notes
        return phraseSubstituteEn(s)
    }

    private val PHRASE_SUBS_EN: List<Pair<String, String>> = listOf(
        "传统神煞提示不等于现实中必然发生灾祸。" to "Traditional cultural note; not a literal prediction.",
        "这是传统神煞提示，不等于现实中必然发生灾祸。" to "Traditional cultural note; not a literal prediction.",
        "正在筛选 " to "Scanning ",
        " · 筛选结果" to " · Results",
        " · 时段依据" to " · Slot Basis",
        " · 黄历择日" to " · Auspicious Selection",
        " · 北京时间" to " · Beijing Time",
        "北京时间" to "Beijing Time",
        "出生时刻：" to "Birth Time: ",
        " · 点击修改" to " · Tap to change",
        "选择流年 · " to "Annual Luck · ",
        "选择流月 · " to "Solar Months · ",
        "选择流日 · " to "Solar Days · ",
        "已自动定位到今天 " to "Auto-focused on today ",
        "强根 " to "Strong Roots ",
        "弱根 " to "Weak Roots ",
        "当前 " to "Current ",
        "原局 " to "Natal ",
        "上升 " to "Up ",
        "下降 " to "Down ",
        "起运" to " luck start",
        "大运" to " Decade",
        "流年" to " Year",
        "流月" to " Month",
        "流日" to " Day",
        "年柱" to "Year Pillar",
        "月柱" to "Month Pillar",
        "日柱" to "Day Pillar",
        "时柱" to "Hour Pillar",
        "天干" to "Stem ",
        "地支" to "Branch ",
        "为正官" to " is Direct Officer",
        "为七杀" to " is Seven Killings",
        "为偏官" to " is Seven Killings",
        "为正财" to " is Direct Wealth",
        "为偏财" to " is Indirect Wealth",
        "为正印" to " is Direct Resource",
        "为偏印" to " is Indirect Resource",
        "为食神" to " is Eating God",
        "为伤官" to " is Hurting Officer",
        "为比肩" to " is Friend",
        "为劫财" to " is Rob Wealth",
        "六合" to " Six-Harmony",
        "三合" to " Three-Harmony",
        "三会" to " Directional-Alliance",
        "相冲" to " Clash",
        "相刑" to " Punishment",
        "三刑" to " Triple-Punishment",
        "自刑" to " Self-Punishment",
        "相害" to " Harm",
        "相破" to " Break",
        "五合" to " Stem-Combine",
        "虚岁" to " nominal age",
        "重新测算" to "Recalculate ",
        "正在计算" to "Calculating ",
        "查看原局 · " to "Inspect Natal · ",
        "直接看" to "Key Years for ",
        "重点年份" to "",
        "顺排" to "Forward",
        "逆排" to "Reverse",
        "黄道吉日" to "Auspicious Day",
        "黑道日" to "Inauspicious Day",
        "从强" to "Follow Strong",
        "从弱" to "Follow Weak",
        "日主" to "Day Master",
        "根气" to "Roots",
        "不得助" to "No Peer Help",
        "得助" to "Peer Help",
        "有效五行" to "Effective Element ",
        "四土变性" to "Four-Earth Shift",
        "变性为" to " shifts to ",
        "天干合化" to "Stem Combination",
        "生扶总分" to "Support Score",
        "克泄耗总分" to "Drain Score",
        "综合" to "Total ",
        "保留" to "retained ",
        "藏" to " hides ",
        "为强根" to " (Strong Root)",
        "为弱根" to " (Weak Root)",
        "为微根" to " (Minor Root)",
        "无强根" to "No Strong Root",
        "身强" to "Strong",
        "身偏强" to "Slightly Strong",
        "均衡" to "Balanced",
        "身偏弱" to "Slightly Weak",
        "身弱" to "Weak",
        "极弱" to "Very Weak",
        "用神" to "Useful God",
        "喜神" to "Favorable God",
        "刑四墓 · 四击年与四击日" to "Four-Strike Year & Day Caution",
        "刑四墓 · 四击日" to "Four-Strike Day Caution",
        "刑四墓 · 四击年" to "Four-Strike Year Caution",
        "方向旺财" to "Wealth Direction",
        "财星" to "Wealth Star",
        "印星" to "Resource Star",
        "比劫" to "Peer Star",
        "食伤" to "Output Star",
        "官杀" to "Officer Star",
        "东方" to "East",
        "南方" to "South",
        "西方" to "West",
        "北方" to "North",
        "城市中心" to "City Center",
        "公历" to "Solar",
        "农历" to "Lunar",
        "男" to "Male",
        "女" to "Female",
        "分" to " pts",
    )

    private val BAZI_TECH_SUBS_EN: List<Pair<String, String>> = listOf(
        "命局未成六合或三合局" to "No Six-Harmony or Three-Harmony formed in natal chart",
        "未见明显合、冲、刑、害或破" to "No major combinations, clashes, punishments, or harms",
        "未见天干五合" to "No Heavenly Stem combinations",
        "判定次序：月令 > 根气 > 透干 > 生扶克泄耗 > 合冲刑害" to "Order: Season > Roots > Stems > Support/Drain > Interactions",
        "日干不计入普通力量" to "Day Stem excluded from ordinary weight",
        "各层地支" to "All Branches",
        "原支保留" to "original branches retained",
        "双方力量" to "power ",
        "相关地支力量" to "related branch power ",
        "只论合不论化" to "combines without full transformation",
        "化神既未得令也未成势" to "transforming element lacks season & momentum",
        "化神无根" to "transforming element lacks root",
        "合局受严重冲刑破害" to "combination disrupted by clash/punishment",
        "但未透干，成化层级偏弱" to "not revealed on Stems, partial transformation",
        "并已透干" to "revealed on Stems",
        "未受刑冲破害" to "undisrupted",
        "月支藏干未透，月、年、时三干皆为比劫" to "Monthly hidden stems unrevealed; Year/Month/Hour stems are Peers",
        "月支藏干未透，取三干中气势较强的" to "Monthly hidden stems unrevealed; strongest hidden stem selected: ",
        "命局未见" to "Absent in natal chart",
        "日未列出" to "Day: Unlisted",
        "时未列出" to "Hour: Unlisted",
        "日资料不足" to "Day: Limited",
        "时资料不足" to "Hour: Limited",
        "日宜" to "Day: Suitable",
        "日忌" to "Day: Avoid",
        "时宜" to "Hour: Suitable",
        "时忌" to "Hour: Avoid",
        "未见" to "Absent",
        "大运支" to "Decade Branch ",
        "流年支" to "Annual Branch ",
        "流月支" to "Monthly Branch ",
        "流日支" to "Daily Branch ",
        "年干" to "Year Stem ",
        "月干" to "Month Stem ",
        "日干" to "Day Stem ",
        "时干" to "Hour Stem ",
        "年支" to "Year Branch ",
        "月支" to "Month Branch ",
        "日支" to "Day Branch ",
        "时支" to "Hour Branch ",
        "四支" to "4 Branches",
        "本气" to " main qi ",
        "中气" to " middle qi ",
        "余气" to " residual qi ",
        "透于" to " revealed on ",
        "司令" to " commands season",
        "含月令后" to "With Seasonal Command",
        "月令独立修正" to "Seasonal adjustment",
        "月令修正" to "seasonal adj. ",
        "月令" to "Season ",
        "加权后" to "weighted: ",
        "比劫" to "Peers",
        "食伤" to "Output",
        "官杀" to "Officer",
        "正格" to "Standard Pattern",
        "外格命中" to "Special Pattern: ",
        "生扶" to "Support ",
        "克泄耗" to "Drain/Control ",
        "有效力" to "power ",
        "普通力量净值" to "Net ordinary power",
        "生扶有效力" to "Support power ",
        "克泄耗有效力" to "Drain/control power ",
        "旺衰指数" to "Strength index ",
        "模拟增加后" to "Simulated ",
        "有过旺风险" to "over-strength risk",
        "可能损伤" to "May disrupt ",
        "位置权重" to "weight ",
        "支藏" to "Hidden: ",
        "干" to "Stem ",
        "支" to "Branch ",
        "帮身" to " (supports)",
        "生身" to " (nurtures)",
        "泄身" to " (expresses)",
        "耗身" to " (spends)",
        "克身" to " (controls)",
        "与" to " & ",
        "落" to "at ",
        "（" to " (",
        "）" to ")",
        "：" to ": ",
        "，" to ", ",
        "、" to ", ",
        "；" to "; ",
        "。" to ".",
        "·" to " · ",
    )

    private fun phraseSubstituteEn(input: String): String {
        var out = input
        for ((k, v) in PHRASE_SUBS_EN) {
            if (out.contains(k)) out = out.replace(k, v)
        }
        for ((k, v) in BAZI_TECH_SUBS_EN) {
            if (out.contains(k)) out = out.replace(k, v)
        }
        // Replace any remaining 2-char pillars, 10 gods, elements, stems, branches, zodiacs, or short codes
        for ((k, v) in EnDomainDictionaries.TEN_GODS) {
            if (out.contains(k)) out = out.replace(k, " $v ")
        }
        for ((k, v) in EnDomainDictionaries.FIVE_ELEMENTS) {
            if (out.contains(k)) out = out.replace(k, " $v ")
        }
        for ((k, v) in EnDomainDictionaries.ZODIACS) {
            if (out.contains(k)) out = out.replace(k, v)
        }
        for ((k, v) in EnDomainDictionaries.STEMS) {
            if (out.contains(k)) out = out.replace(k, "$v ")
        }
        for ((k, v) in EnDomainDictionaries.BRANCHES) {
            if (out.contains(k)) out = out.replace(k, "$v ")
        }
        val extraSingle = mapOf(
            "劫" to "RobW", "比" to "Friend", "食" to "EatG", "伤" to "HurtO",
            "财" to "DirW", "才" to "IndW", "官" to "DirO", "杀" to "7Kill",
            "印" to "DirR", "枭" to "IndR", "冲" to " clash", "刑" to " punishment",
            "害" to " harm", "破" to " break", "合" to " combine", "化" to " transforms to ",
            "格" to " Pattern", "占比" to " share ", "再增" to "adding more ", "为" to " is ",
            "含" to "With ", "后" to "", "以" to "by ", "得势" to "supported", "不得令" to "out of season", "得令" to "in season",
        )
        for ((k, v) in extraSingle) {
            if (out.contains(k)) out = out.replace(k, v)
        }
        return out.replace(Regex(" +"), " ").trim()
    }

    private fun weekdayEn(ch: String): String = when (ch.takeLast(1)) {
        "一" -> "Mon"
        "二" -> "Tue"
        "三" -> "Wed"
        "四" -> "Thu"
        "五" -> "Fri"
        "六" -> "Sat"
        else -> "Sun"
    }

    private fun weekdayFullEn(ch: String): String = when (ch.takeLast(1)) {
        "一" -> "Monday"
        "二" -> "Tuesday"
        "三" -> "Wednesday"
        "四" -> "Thursday"
        "五" -> "Friday"
        "六" -> "Saturday"
        else -> "Sunday"
    }

    private val LUNAR_MONTHS = mapOf(
        "正" to 1, "一" to 1, "二" to 2, "三" to 3, "四" to 4, "五" to 5, "六" to 6,
        "七" to 7, "八" to 8, "九" to 9, "十" to 10, "冬" to 11, "十一" to 11, "腊" to 12, "十二" to 12,
    )

    private val LUNAR_DAYS = mapOf(
        "初一" to 1, "初二" to 2, "初三" to 3, "初四" to 4, "初五" to 5,
        "初六" to 6, "初七" to 7, "初八" to 8, "初九" to 9, "初十" to 10,
        "十一" to 11, "十二" to 12, "十三" to 13, "十四" to 14, "十五" to 15,
        "十六" to 16, "十七" to 17, "十八" to 18, "十九" to 19, "二十" to 20,
        "廿一" to 21, "廿二" to 22, "廿三" to 23, "廿四" to 24, "廿五" to 25,
        "廿六" to 26, "廿七" to 27, "廿八" to 28, "廿九" to 29, "三十" to 30,
    )

    fun lunarTextToEn(raw: String): String? {
        val clean = raw.trim()
        LUNAR_DAYS[clean]?.let { return "D$it" }
        val isLeap = clean.startsWith("闰")
        val body = clean.removePrefix("闰")
        val monthIdx = body.indexOf("月")
        if (monthIdx > 0) {
            val mKey = body.substring(0, monthIdx)
            val mNum = LUNAR_MONTHS[mKey] ?: return null
            val dayPart = body.substring(monthIdx + 1)
            val prefix = if (isLeap) "Leap Month $mNum" else "Month $mNum"
            if (dayPart.isEmpty()) return if (isLeap) "LpM$mNum" else "Lm$mNum"
            val dNum = LUNAR_DAYS[dayPart] ?: return null
            return "$prefix, Day $dNum"
        }
        return null
    }

    fun localizeEncyclopedia(entry: EncyclopediaEntry, lang: ResolvedLanguage): EncyclopediaEntry = when (lang) {
        ResolvedLanguage.ZH_HANS -> entry
        ResolvedLanguage.ZH_HANT -> EncyclopediaEntry(
            title = ZhHantConverter.convert(entry.title),
            badge = ZhHantConverter.convert(entry.badge),
            summary = ZhHantConverter.convert(entry.summary),
            currentDetail = ZhHantConverter.convert(entry.currentDetail),
            referenceNote = ZhHantConverter.convert(entry.referenceNote),
        )
        ResolvedLanguage.EN -> {
            val enTitle = localizeEncyclopediaTitleEn(entry.title)
            val enBadge = EXACT_EN[entry.badge] ?: localizeEn(entry.badge).let {
                if (Regex("[\u4e00-\u9fff]").containsMatchIn(it)) "Almanac & Bazi Guide" else it
            }
            val timestamp = Regex("""\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}""").find(entry.currentDetail)?.value
            val enDetail = buildString {
                append("In this chart / date: $enTitle.")
                if (timestamp != null) {
                    append(" Exact astronomical transition time: $timestamp (Beijing Time, UTC+8).")
                }
                append(" Evaluated according to traditional Chinese astronomical-calendrical and Ziping Bazi sexagenary rules.")
            }
            EncyclopediaEntry(
                title = enTitle,
                badge = enBadge,
                summary = "$enTitle — a classical concept in the traditional Chinese Almanac (Tongshu) and Four Pillars (Bazi) framework, describing seasonal qi transitions, directional harmony, and symbolic chart relationships.",
                currentDetail = enDetail,
                referenceNote = "Traditional calendar and Bazi entries reflect historical Chinese astronomy and folk customs; combine them thoughtfully with modern scheduling and practical judgment.",
            )
        }
    }
    private fun localizeEncyclopediaTitleEn(rawTitle: String): String {
        EXACT_EN[rawTitle]?.let { return it }
        Regex("""^(.+)（(.+)时\s*·\s*([0-9:–\-]+)）$""").matchEntire(rawTitle)?.let { m ->
            return "${localizeEn(m.groupValues[1])} (${EnDomainDictionaries.pillarEn(m.groupValues[2])} · ${m.groupValues[3]})"
        }
        Regex("""^十二建除值星\s*·\s*(.)日$""").matchEntire(rawTitle)?.let { m ->
            return "12 Duty Officer · ${EnDomainDictionaries.TWELVE_DUTIES[m.groupValues[1]] ?: m.groupValues[1]}"
        }
        Regex("""^(.+)地支藏干（(.)）$""").matchEntire(rawTitle)?.let { m ->
            return "${localizeEn(m.groupValues[1])} Hidden Stems (${EnDomainDictionaries.pillarEn(m.groupValues[2])})"
        }
        Regex("""^(.+)旬空（空亡：(.+)）$""").matchEntire(rawTitle)?.let { m ->
            return "${localizeEn(m.groupValues[1])} Void (${EnDomainDictionaries.pillarEn(m.groupValues[2])})"
        }
        Regex("""^日主旺衰（(.+)）$""").matchEntire(rawTitle)?.let { m ->
            return "Day Master Strength (${localizeEn(m.groupValues[1])})"
        }
        Regex("""^日主（(.)）$""").matchEntire(rawTitle)?.let { m ->
            return "Day Master (${EnDomainDictionaries.pillarEn(m.groupValues[1])})"
        }
        val mapped = rawTitle
            .replace("三元九运", "Era & Period")
            .replace("二十八星宿", "28 Star Mansion")
            .replace("值日紫白九星", "Nine Flying Star")
            .replace("六曜", "Six Yao")
            .replace("十二天神", "12 Heavenly Deity")
            .replace("天文月相", "Moon Phase")
            .replace("每日冲煞", "Daily Clash & Sha")
            .replace("六十甲子纳音", "60 Na Yin")
            .replace("十二地支", "Earthly Branch")
            .replace("十天干", "Heavenly Stem")
            .replace("十神详解", "Ten Gods")
            .replace("命盘格局", "Chart Pattern")
            .replace("四柱宫位", "Four Pillars")
        val result = mapped.split("·").joinToString(" · ") { part ->
            val p = part.trim()
            if (p.length <= 2) EnDomainDictionaries.pillarEn(p).let { if (it != p) it else localizeEn(p) }
            else localizeEn(p)
        }
        return if (Regex("[\u4e00-\u9fff]").containsMatchIn(result)) "Traditional Almanac & Bazi Reference" else result
    }

    fun localizeYijiMeaning(term: String, rawMeaning: String, lang: ResolvedLanguage): String = when (lang) {
        ResolvedLanguage.ZH_HANS -> rawMeaning
        ResolvedLanguage.ZH_HANT -> ZhHantConverter.convert(rawMeaning)
        ResolvedLanguage.EN -> EnDomainDictionaries.yijiMeaningEn(term)
    }
}

@Composable
@ReadOnlyComposable
fun loc(text: String): String = AppLocalization.localize(text, LocalAppLanguage.current)

fun AppLanguage.localizedLabel(lang: ResolvedLanguage): String = when (this) {
    AppLanguage.SYSTEM -> trLang(lang, "跟随系统", "System")
    AppLanguage.SIMPLIFIED_CHINESE -> "简体中文"
    AppLanguage.TRADITIONAL_CHINESE -> "繁體中文"
    AppLanguage.ENGLISH -> "English"
}

fun AppThemeMode.localizedLabel(lang: ResolvedLanguage): String = when (this) {
    AppThemeMode.SYSTEM -> trLang(lang, "跟随系统", "System")
    AppThemeMode.LIGHT -> trLang(lang, "浅色", "Light")
    AppThemeMode.DARK -> trLang(lang, "深色", "Dark")
}

fun BaziGender.localizedLabel(lang: ResolvedLanguage): String = when (this) {
    BaziGender.MALE -> trLang(lang, "男", "Male")
    BaziGender.FEMALE -> trLang(lang, "女", "Female")
}

fun DayMasterStrength.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun ShenshaNature.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun LedgerEntryType.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun LedgerPeriod.localizedLabel(lang: ResolvedLanguage): String = when (this) {
    LedgerPeriod.DAY -> trLang(lang, "日", "Day", "日")
    LedgerPeriod.WEEK -> trLang(lang, "周", "Week", "週")
    LedgerPeriod.MONTH -> trLang(lang, "月", "Month", "月")
    LedgerPeriod.QUARTER -> trLang(lang, "季度", "Quarter", "季度")
    LedgerPeriod.YEAR -> trLang(lang, "年", "Year", "年")
}
fun FiveElement.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun FiveElement.localizedDirection(lang: ResolvedLanguage): String = AppLocalization.localize(direction, lang)
fun ElectionActivity.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun ElectionVerdict.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun ElectionGrade.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun EventTopic.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun EventLayer.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun BirthCalendarType.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)
fun MarriageStatus.localizedLabel(lang: ResolvedLanguage): String = AppLocalization.localize(displayName, lang)

fun LunarDate.localizedText(lang: ResolvedLanguage): String = when (lang) {
    ResolvedLanguage.ZH_HANS -> "农历 $displayText"
    ResolvedLanguage.ZH_HANT -> ZhHantConverter.convert("农历 $displayText")
    ResolvedLanguage.EN -> "Lunar ${if (isLeapMonth) "Leap " else ""}Month $month, Day $day"
}
