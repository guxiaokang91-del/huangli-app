package com.example.huangli.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

enum class ElectionActivity(val displayName: String, val term: String) {
    ENTER_HOME("新居入宅", "入宅"),
    MOVE("搬迁移徙", "移徙"),
    MARRY("结婚嫁娶", "嫁娶"),
    ENGAGE("订婚纳采", "订盟"),
    OPEN("开业开市", "开市"),
    CONTRACT("签约立券", "立券"),
    TRADE("交易买卖", "交易"),
    BUY_PROPERTY("买房置产", "置产"),
    COLLECT_WEALTH("纳财收款", "纳财"),
    RENOVATE("装修修造", "修造"),
    BREAK_GROUND("动土兴工", "动土"),
    SET_BED("安床设帐", "安床"),
    TAKE_OFFICE("入职赴任", "赴任"),
    TRAVEL("出行", "出行"),
    PRAY("祈福许愿", "祈福"),
    OFFSPRING("求嗣添丁", "求嗣"),
    CONSECRATE("开光安神", "开光"),
    MEDICAL("求医治病", "求医"),
    WORSHIP("祭祀拜祖", "祭祀"),
    BURIAL("安葬礼俗", "安葬"),
    CUSTOM("自定义事项", ""),
}

/**
 * Maps custom user-entered event text to an authentic Tyme4j 1.5.1 classical Taboo term
 * without altering the underlying day/hour suitability or grade calculation rules.
 */
object ElectionCustomTermResolver {
    val QUICK_SUGGESTIONS: List<String> = listOf(
        "提车", "领证", "理发", "上梁", "作灶", "安门", "拆卸", "扫舍", "挂匾", "入学", "会亲友", "立碑",
    )

    val CATEGORY_CATALOG: List<Pair<String, List<String>>> = listOf(
        "热门查询" to listOf(
            "嫁娶", "理发", "入宅", "出行", "移徙", "安葬", "作灶", "出火",
            "栽种", "开市", "祈福", "纳畜", "祭祀", "馀事勿取", "捕捉",
        ),
        "生活吉日" to listOf(
            "出行", "移徙", "分居", "出火", "剃头", "理发", "习艺", "栽种",
            "纳畜", "捕捉", "畋猎", "教牛马", "会友", "探病", "放水", "整手足甲",
            "求医", "治病", "安机械", "牧养", "会亲友", "伐木", "架马", "入学",
            "扫舍", "结网", "安碓磑", "取渔", "针灸", "雕刻", "割蜜", "雇庸",
            "求医疗病", "见贵", "词讼",
        ),
        "财产吉日" to listOf(
            "开市", "挂匾", "纳财", "立券交易", "交易", "立券", "开仓", "买车",
            "经络", "造车器", "酝酿", "赴任", "置产", "出货财", "求财",
        ),
        "建筑吉日" to listOf(
            "入宅", "安香", "安门", "修造", "起基动土", "定磉", "上梁", "归岫",
            "起基", "动土", "竖柱", "开井开池", "作陂放水", "拆卸", "破屋坏垣", "补垣",
            "伐木做梁", "作灶", "解除", "开柱眼", "穿屏扇架", "开厕", "造仓库", "塞穴",
            "断蚁", "平治道涂", "造畜稠", "筑堤", "修饰垣墙", "掘井", "破屋", "开池",
            "造桥", "造屋", "坏垣", "作梁", "造仓", "造船", "合脊", "作厕",
            "开渠", "启钻", "盖屋", "修门", "盖屋合脊",
        ),
        "祭祀" to listOf(
            "祀灶", "焚香", "谢土", "祭祀", "祈福", "求嗣", "开光", "齐醮",
            "斋醮", "沐浴", "酬神", "造庙", "塑绘", "普渡", "修坟", "破土",
            "合寿木", "入殓", "移柩", "开生坟", "安葬", "立碑", "成服", "除服",
        ),
    )

    fun matchBuiltInActivity(term: String): ElectionActivity? =
        ElectionActivity.entries.firstOrNull { it != ElectionActivity.CUSTOM && it.term == term }

    val FALLBACK_CLASSICAL_TERMS: List<Pair<String, String>> = listOf(
        "祈福" to "祈福吉事",
        "交易" to "交易买卖",
        "会亲友" to "宴请聚会",
        "开市" to "开业庆典",
        "出行" to "出行办事",
        "修造" to "营建修缮",
    )

    private val ACTIVE_TYME_TERMS: Set<String> = setOf(
        "嫁娶", "订盟", "纳采", "问名", "纳婿", "归宁", "安床", "合帐", "冠笄", "进人口", "裁衣", "分居",
        "入宅", "移徙", "安香", "出火", "安门", "修门", "修造", "动土", "起基", "竖柱", "上梁", "作梁",
        "盖屋", "合脊", "架马", "开柱眼", "作灶", "解除", "扫舍", "拆卸", "破屋", "坏垣", "补垣", "塞穴",
        "修饰垣墙", "平治道涂", "开池", "掘井", "开渠", "筑堤", "放水", "造桥", "造仓", "开厕", "造畜稠",
        "开市", "挂匾", "立券", "交易", "纳财", "求财", "开仓", "出货财", "置产", "雇佣", "安机械", "造车器",
        "出行", "赴任", "会亲友", "见贵", "入学", "习艺", "理发", "沐浴", "整手足甲", "乘船", "造船", "渡水",
        "求医", "治病", "针灸", "探病", "词讼", "祭祀", "祈福", "求嗣", "开光", "塑绘", "斋醮", "酬神",
        "造庙", "谢土", "普渡", "栽种", "牧养", "纳畜", "教牛马", "伐木", "捕捉", "畋猎", "取渔", "结网",
        "雕刻", "经络", "安碓磑", "断蚁", "归岫", "割蜜",
        "破土", "安葬", "启钻", "修坟", "立碑", "开生坟", "合寿木", "入殓", "移柩", "行丧", "成服", "除服",
    )

    private val COLLOQUIAL_KEYWORD_MAP: List<Pair<String, String>> = listOf(
        "提车" to "交易", "买车" to "交易", "购车" to "交易", "摇号" to "祈福",
        "领证" to "嫁娶", "登记" to "嫁娶", "婚礼" to "嫁娶", "婚宴" to "嫁娶", "结婚" to "嫁娶", "出嫁" to "嫁娶",
        "订婚" to "订盟", "提亲" to "纳采", "定亲" to "订盟", "下聘" to "纳采", "彩礼" to "纳采", "相亲" to "会亲友",
        "乔迁" to "入宅", "新房" to "入宅", "进宅" to "入宅", "温居" to "入宅",
        "搬家" to "移徙", "搬迁" to "移徙", "迁居" to "移徙", "搬办公室" to "移徙",
        "装修" to "修造", "装潢" to "修造", "开工" to "修造", "翻新" to "修造", "改建" to "修造",
        "拆旧" to "拆卸", "砸墙" to "拆卸", "拆迁" to "拆卸", "拆除" to "拆卸",
        "封顶" to "上梁", "浇筑" to "上梁", "奠基" to "动土", "挖土" to "动土",
        "装门" to "安门", "换门" to "安门", "大门" to "安门",
        "装灶" to "作灶", "安灶" to "作灶", "开火" to "作灶",
        "买床" to "安床", "铺床" to "安床", "换床" to "安床",
        "大扫除" to "扫舍", "打扫" to "扫舍", "保洁" to "扫舍", "除秽" to "解除",
        "开业" to "开市", "开张" to "开市", "营业" to "开市", "剪彩" to "开市",
        "挂牌" to "挂匾", "揭牌" to "挂匾", "招牌" to "挂匾",
        "签合同" to "立券", "签约" to "立券", "签单" to "立券", "网签" to "立券",
        "买房" to "置产", "购房" to "置产", "过户" to "置产", "收房" to "置产", "买商铺" to "置产",
        "买卖" to "交易", "成交" to "交易", "收款" to "纳财", "回款" to "纳财", "领钱" to "纳财", "存钱" to "纳财",
        "发货" to "出货财", "进货" to "开仓", "招工" to "雇佣", "招聘" to "雇佣", "装设备" to "安机械",
        "入职" to "赴任", "报到" to "赴任", "上任" to "赴任", "升职" to "赴任",
        "旅游" to "出行", "出差" to "出行", "远行" to "出行", "自驾" to "出行", "出国" to "出行",
        "开学" to "入学", "报名" to "入学", "拜师" to "入学", "考试" to "祈福",
        "剪发" to "理发", "剪头" to "理发", "剃胎毛" to "理发", "剃头" to "理发", "美发" to "理发", "洗澡" to "沐浴",
        "看病" to "求医", "手术" to "求医", "拔牙" to "求医", "体检" to "求医", "就医" to "求医", "吃药" to "治病",
        "备孕" to "求嗣", "求子" to "求嗣", "生子" to "求嗣", "剖腹产" to "求嗣", "满月" to "祈福", "周岁" to "祈福",
        "拜佛" to "祈福", "烧香" to "祈福", "许愿" to "祈福", "还愿" to "酬神", "安神" to "安香", "供奉" to "开光",
        "聚会" to "会亲友", "宴请" to "会亲友", "聚餐" to "会亲友", "拜访" to "会亲友", "探亲" to "会亲友",
        "见领导" to "见贵", "见客户" to "会亲友",
        "扫墓" to "祭祀", "祭祖" to "祭祀", "上坟" to "祭祀", "迁坟" to "启钻", "拾金" to "启钻", "下葬" to "安葬",
        "种树" to "栽种", "种花" to "栽种", "养宠" to "纳畜", "领养" to "纳畜",
        "馀事勿取" to "馀事勿取", "余事勿取" to "馀事勿取",
        "立券交易" to "立券", "起基动土" to "动土", "开井开池" to "掘井",
        "作陂放水" to "放水", "破屋坏垣" to "破屋", "伐木做梁" to "作梁",
        "盖屋合脊" to "盖屋", "求医疗病" to "求医", "齐醮" to "斋醮",
        "焚香" to "祭祀", "祀灶" to "祭祀", "雇庸" to "雇佣",
        "造仓库" to "造仓", "作厕" to "开厕", "会友" to "会亲友",
        "定磉" to "起基", "穿屏扇架" to "修造", "造屋" to "盖屋", "酝酿" to "纳财",
    )

    /**
     * Returns the matched classical Taboo term if recognized from exact or colloquial keywords, or null if ambiguous.
     */
    fun resolve(customInput: String): String? {
        val clean = customInput.trim()
        if (clean.isEmpty()) return null
        if (clean in ACTIVE_TYME_TERMS) return clean
        COLLOQUIAL_KEYWORD_MAP.firstOrNull { (kw, _) -> clean.contains(kw) }?.let { return it.second }
        // Check longest classical term contained inside user input (e.g. "吉日上梁" -> "上梁")
        ACTIVE_TYME_TERMS
            .sortedByDescending { it.length }
            .firstOrNull { clean.contains(it) }
            ?.let { return it }
        return null
    }
}

data class ElectionRequest(
    val activity: ElectionActivity,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val weekendsOnly: Boolean = false,
    val startHour: Int = 7,
    val endHour: Int = 21,
    val participants: List<SavedBazi> = emptyList(),
    val excludePersonalClashes: Boolean = false,
    val zoneId: ZoneId = ZoneId.of("Asia/Shanghai"),
    val customTitle: String = "",
    val customTerm: String = "",
) {
    val effectiveTitle: String
        get() = customTitle.trim().ifBlank { activity.displayName }

    val effectiveTerm: String
        get() = customTerm.trim().ifBlank { activity.term }

    init {
        require(zoneId == ZoneId.of("Asia/Shanghai")) { "当前择日使用北京时间" }
        require(effectiveTerm.isNotBlank()) { "请输入或选择要办理的事项" }
        require(startDate.year in 1900..2100 && endDate.year in 1900..2100) { "请选择1900—2100年的日期" }
        require(ChronoUnit.DAYS.between(startDate, endDate) in 0..365) { "日期范围须为1—366天，结束日期不能早于开始日期" }
        require(startHour in 0..23 && endHour in 1..24 && endHour > startHour) { "结束时刻须晚于开始时刻" }
        require(participants.size <= 2 && participants.map { it.id }.distinct().size == participants.size) { "最多选择两个不同命盘" }
    }
}

enum class ElectionVerdict(val displayName: String) { SUITABLE("宜"), AVOID("忌"), UNKNOWN("未列出") }
enum class ElectionGrade(val displayName: String) {
    PREFERRED("优先候选"), ALTERNATIVE("备选"), INSUFFICIENT("资料不足"), REJECTED("不建议"),
}

data class ElectionEvidence(val title: String, val detail: String, val ruleId: String, val source: String)

data class ElectionSlot(
    val start: LocalDateTime,
    val endExclusive: LocalDateTime,
    val pillars: List<String>,
    val lunarText: String,
    val deity: String,
    val yellowPath: Boolean,
    val dayVerdict: ElectionVerdict,
    val hourVerdict: ElectionVerdict,
    val grade: ElectionGrade,
    val evidence: List<ElectionEvidence>,
    val personalNotes: List<String> = emptyList(),
) {
    val id: String get() = "$start/$endExclusive"
}

data class ElectionDayResult(val date: LocalDate, val slots: List<ElectionSlot>) {
    val grade: ElectionGrade get() = slots.minBy { it.grade.ordinal }.grade
}

data class ElectionResult(
    val request: ElectionRequest,
    val days: List<ElectionDayResult>,
    val scannedDays: Int,
    val ruleVersion: String,
)

data class SavedElection(
    val id: String,
    val activity: ElectionActivity,
    val participants: List<String>,
    val slot: ElectionSlot,
    val ruleVersion: String,
    val customTitle: String = "",
) {
    val effectiveTitle: String
        get() = customTitle.trim().ifBlank { activity.displayName }
}
