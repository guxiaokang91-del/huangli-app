package com.example.huangli.ui.ledger

import java.math.BigDecimal
import java.time.LocalDate

data class VoucherOcrResult(
    val amountText: String? = null,
    val primaryVoucherNo: String? = null,
    val candidateVouchers: List<String> = emptyList(),
    val date: LocalDate? = null,
    val timeText: String? = null,
    val counterparty: String? = null,
    val suggestedAccount: String? = null,
    val suggestedCategory: String? = null,
    val rawText: String = "",
) {
    val hasAnyRecognizedField: Boolean
        get() = !amountText.isNullOrBlank() ||
            !primaryVoucherNo.isNullOrBlank() ||
            date != null ||
            !counterparty.isNullOrBlank()
}

/**
 * Pure Kotlin multi-field extractor for Chinese & English receipts, VAT/electronic invoices,
 * WeChat/Alipay payment slips, POS slips, delivery waybills, and handwritten/printed vouchers.
 */
object VoucherOcrParser {

    private val VOUCHER_LABEL_HIGH = listOf(
        "数电票号码", "发票号码", "票据号码", "发票号", "凭证字号", "记账凭证", "凭证编号", "凭证号",
        "单据编号", "单据号码", "单据号", "收据编号", "收据号", "出库单号", "入库单号", "送货单号", "销售单号", "采购单号",
        "销售票号", "小票编号", "小票号", "交易单号", "交易流水号", "支付流水号", "商户单号", "订单编号", "订单号", "支付单号", "付款单号", "收银单号", "流水号", "账单号",
        "运单号", "快递单号", "检索参考号", "参考号",
        "invoice no", "invoice#", "inv no", "inv#", "voucher no", "receipt no", "receipt#",
        "order no", "order id", "transaction id", "trans id", "ref no", "ref#",
    )

    private val GENERIC_NO_PREFIX = Regex(
        """(?i)(?:单号|编号|票号|\bNO\.?|\bNo\.?)\s*[:：#]?\s*([A-Za-z0-9][A-Za-z0-9\-_]{4,31})""",
    )

    private val TAX_ID_CONTEXT = listOf(
        "纳税人识别号", "统一社会信用代码", "信用代码", "税号", "开户行", "银行账号", "卡号",
        "电话", "手机", "热线", "座机", "传真", "客服", "地址",
        "收银员", "营业员", "操作员", "工号", "店号", "门店号", "机号", "终端号", "桌号",
    )

    private val AMOUNT_TIER1_LABELS = listOf(
        "价税合计(小写)", "价税合计（小写）", "价税合计", "(小写)", "（小写）", "小写",
        "实付金额", "实收金额", "实付", "实收", "支付金额", "付款金额", "转账金额", "收款金额",
        "微信钱包", "微信支付", "支付宝支付", "云闪付", "现金支付", "刷卡金额", "结算金额", "折后金额",
        "应付金额", "合计金额", "总计金额", "消费合计", "订单金额", "总金额", "应收", "总计", "合计",
        "grand total", "amount paid", "total amount", "net total", "total",
    )

    private val AMOUNT_EXCLUDE_CONTEXT = listOf(
        "优惠", "立减", "折扣", "减免", "抹零", "找零", "税额", "税率", "单价", "余额", "积分", "电话", "热线", "编号", "号码", "单号", "票号",
    )

    private val MERCHANT_LABELS = listOf(
        "销售方名称", "销方名称", "收款方全称", "商户全称", "商户名称", "收款商户", "收款方", "收款人", "商家名称", "店名", "门店名称",
    )

    private val STORE_SUFFIX_REGEX = Regex(
        """^[\u4e00-\u9fa5A-Za-z0-9（）()·\-]{3,24}(?:有限公司|有限责任公司|超市|百货|商场|商城|购物中心|便利店|药房|大药房|药店|医院|卫生院|诊所|加油站|石化|石油|酒店|宾馆|餐饮|饭店|餐厅|酒楼|火锅|咖啡|茶饮|烘焙|旗舰店|专卖店|连锁店|广场店|分店|总店|经营部|商行|工作室|店)$""",
    )
    private val STORE_TITLE_EXCLUDE_WORDS = listOf(
        "发票", "收据", "银行", "欢迎", "光临", "谢谢", "惠顾", "时间", "日期", "热线", "电话", "收银", "店号", "单号", "票号", "合计", "商品", "进店", "离店",
    )

    private val CODE_TOKEN_REGEX = Regex("""[A-Za-z0-9][A-Za-z0-9\-_]{5,33}""")
    private val PREFIXED_SERIAL_REGEX = Regex("""\b[A-Za-z]{1,5}[-_]?\d{5,26}\b""")
    private val LONG_DIGITS_REGEX = Regex("""\b\d{8,32}\b""")
    private val MOBILE_PHONE_REGEX = Regex("""^1[3-9]\d{9}$""")
    private val LANDLINE_OR_HOTLINE_REGEX = Regex("""^(?:0\d{2,3}-{1,2}\d{7,8}|[48]00[-_]?\d{3}[-_]?\d{4})$""")
    private val PURE_DATE_DIGITS_REGEX = Regex("""^20\d{2}(?:0[1-9]|1[0-2])(?:0[1-9]|[12]\d|3[01])$""")

    private val DECIMAL_MONEY_REGEX = Regex(
        """(?:HK\$|NT\$|MOP\$|S\$|A\$|CA\$|RM|Rp|CHF|AED|USD|EUR|GBP|HKD|TWD|SGD|JPY|KRW|RMB|CNY|[¥￥$€£₩฿₹₱₫])?\s*([0-9]{1,3}(?:,[0-9]{3})+|[0-9]{1,8})(?:\s*[.．]\s*([0-9]{1,2}))(?!\d)\s*元?""",
        RegexOption.IGNORE_CASE,
    )
    private val CURRENCY_INT_OR_DEC_REGEX = Regex(
        """(?:HK\$|NT\$|MOP\$|S\$|A\$|CA\$|RM|Rp|CHF|AED|USD|EUR|GBP|HKD|TWD|SGD|JPY|KRW|RMB|CNY|[¥￥$€£₩฿₹₱₫])\s*([0-9]{1,3}(?:,[0-9]{3})+|[0-9]{1,8})(?:\s*[.．]\s*([0-9]{1,2})(?!\d))?""",
        RegexOption.IGNORE_CASE,
    )
    private val YUAN_SUFFIX_REGEX = Regex(
        """([0-9]{1,3}(?:,[0-9]{3})+|[0-9]{1,7})(?:\s*[.．]\s*([0-9]{1,2})(?!\d))?\s*元""",
    )

    private val DATE_CN_REGEX = Regex("""(?<!\d)(20\d{2})\s*年\s*(\d{1,2})\s*月\s*(\d{1,2})\s*日?(?!\d)""")
    private val DATE_STD_REGEX = Regex("""(?<!\d)(20\d{2})\s*[-/.]\s*(\d{1,2})\s*[-/.]\s*(\d{1,2})(?!\d)""")
    private val TIME_REGEX = Regex("""(?<!\d)([01]?\d|2[0-3])\s*[:：]\s*([0-5]\d)(?:\s*[:：]\s*[0-5]\d)?(?!\d)""")

    fun parse(rawText: String, today: LocalDate = LocalDate.now()): VoucherOcrResult {
        val lines = rawText
            .lines()
            .map { it.trim().replace('\u3000', ' ') }
            .filter { it.isNotBlank() }
        if (lines.isEmpty()) return VoucherOcrResult(rawText = rawText)

        val vouchers = extractVoucherCandidates(lines)
        val amount = extractBestAmount(lines)
        val parsedDate = extractDate(lines, today)
        val parsedTime = extractTime(lines)
        val merchant = extractCounterparty(lines)
        val account = detectAccount(rawText)
        val category = detectCategory(rawText, merchant)

        return VoucherOcrResult(
            amountText = amount,
            primaryVoucherNo = vouchers.firstOrNull(),
            candidateVouchers = vouchers.take(4),
            date = parsedDate,
            timeText = parsedTime,
            counterparty = merchant,
            suggestedAccount = account,
            suggestedCategory = category,
            rawText = rawText,
        )
    }

    private fun extractVoucherCandidates(lines: List<String>): List<String> {
        val scored = linkedMapOf<String, Int>()

        fun record(rawToken: String, score: Int, lineContext: String) {
            val cleaned = rawToken.trim('-', '_', ':', '：', '#', '.', ',', '，', '(', ')', '（', '）')
            if (cleaned.length < 6 || cleaned.length > 34) return
            if (!cleaned.any { it.isDigit() }) return
            // Filter out pure decimal prices
            if (cleaned.matches(Regex("""^\d+\.\d{1,2}$"""))) return
            // Filter out pure YYYY-MM-DD or YYYYMMDD dates unless explicitly labeled with high score
            if (cleaned.matches(Regex("""^20\d{2}[-_]\d{1,2}[-_]\d{1,2}$"""))) return
            if (score < 90 && PURE_DATE_DIGITS_REGEX.matches(cleaned)) return
            // Filter out Chinese 11-digit mobile numbers and landline/400 hotlines unless explicitly labeled
            if (score < 95 && (MOBILE_PHONE_REGEX.matches(cleaned) || LANDLINE_OR_HOTLINE_REGEX.matches(cleaned))) return
            // Filter out 18-char tax IDs if line mentions tax/credit code
            val lowerCtx = lineContext.lowercase()
            if (TAX_ID_CONTEXT.any { lowerCtx.contains(it) } && score < 100) return

            val digitCount = cleaned.count { it.isDigit() }
            if (digitCount < 4) return

            val current = scored[cleaned] ?: Int.MIN_VALUE
            if (score > current) {
                scored[cleaned] = score
            }
        }

        for (i in lines.indices) {
            val line = lines[i]
            val lower = line.lowercase()

            // 1. Check explicit high-confidence voucher/invoice/order labels
            val matchedLabel = VOUCHER_LABEL_HIGH.firstOrNull { lower.contains(it) }
            if (matchedLabel != null) {
                val idx = lower.indexOf(matchedLabel)
                val afterLabel = line.substring(idx + matchedLabel.length)
                    .substringBefore("收银员")
                    .substringBefore("营业员")
                    .substringBefore("操作员")
                    .substringBefore("店号")
                val sameLineTokens = CODE_TOKEN_REGEX.findAll(afterLabel).map { it.value }.toList()
                if (sameLineTokens.isNotEmpty()) {
                    sameLineTokens.forEachIndexed { tIdx, tok ->
                        val bonus = when {
                            matchedLabel.contains("发票号码") || matchedLabel.contains("数电票") || matchedLabel.contains("凭证") || matchedLabel.contains("单据") -> 124
                            matchedLabel.contains("交易单号") || matchedLabel.contains("支付单号") || matchedLabel.contains("订单") -> 118
                            matchedLabel.contains("票号") -> 115
                            else -> 108
                        }
                        record(tok, bonus - tIdx * 5, matchedLabel)
                    }
                } else if (i + 1 < lines.size) {
                    // Multi-row layout: label on line i, value on line i + 1
                    val nextLine = lines[i + 1]
                    val nextLower = nextLine.lowercase()
                    if (VOUCHER_LABEL_HIGH.none { nextLower.contains(it) } && TAX_ID_CONTEXT.none { nextLower.contains(it) }) {
                        CODE_TOKEN_REGEX.findAll(nextLine).take(2).forEachIndexed { tIdx, m ->
                            record(m.value, 102 - tIdx * 5, matchedLabel)
                        }
                    }
                }
            }

            // 2. Check generic "No. xxx" / "单号: xxx" / "编号: xxx"
            GENERIC_NO_PREFIX.findAll(line).forEach { m ->
                record(m.groupValues[1], 92, line)
            }

            // 3. Structural prefixed voucher codes (e.g. SF1528394812, CK-20261204-08, INV20260019)
            if (!TAX_ID_CONTEXT.any { lower.contains(it) }) {
                PREFIXED_SERIAL_REGEX.findAll(line).forEach { m ->
                    record(m.value, 75, line)
                }
                // 4. Long pure numeric invoice / transaction numbers (8..32 digits)
                LONG_DIGITS_REGEX.findAll(line).forEach { m ->
                    val len = m.value.length
                    val baseScore = when (len) {
                        20 -> 72 // 数电票 20位号码
                        8, 10, 12 -> 64 // 传统发票号码/代码
                        in 14..32 -> 68 // 微信/支付宝/银行流水单号
                        else -> 55
                    }
                    record(m.value, baseScore, line)
                }
            }
        }

        return scored.entries
            .sortedByDescending { it.value }
            .map { it.key }
    }

    private fun extractBestAmount(lines: List<String>): String? {
        data class AmountCandidate(val normalized: String, val value: BigDecimal, val score: Int)
        val candidates = mutableListOf<AmountCandidate>()

        fun addCandidate(intPartRaw: String, decPartRaw: String?, score: Int) {
            val intClean = intPartRaw.replace(",", "").trim()
            val decClean = decPartRaw?.trim().orEmpty()
            val combined = if (decClean.isNotEmpty()) "$intClean.$decClean" else intClean
            val bd = runCatching { BigDecimal(combined) }.getOrNull() ?: return
            if (bd <= BigDecimal.ZERO || bd > BigDecimal("99999999")) return
            // Avoid mistaking a 4-digit year like 2026 without decimals as an amount unless currency-prefixed
            if (decClean.isEmpty() && bd.toInt() in 1990..2099 && score < 95) return
            val formatted = bd.stripTrailingZeros().let { stripped ->
                if (stripped.scale() <= 0) stripped.setScale(0).toPlainString()
                else bd.setScale(decClean.length.coerceIn(1, 2), java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
            }
            candidates.add(AmountCandidate(formatted, bd, score))
        }

        for (i in lines.indices) {
            val line = lines[i]
            val lower = line.lowercase()
            val hasExclude = AMOUNT_EXCLUDE_CONTEXT.any { lower.contains(it) }

            val matchedLabel = AMOUNT_TIER1_LABELS.firstOrNull { lower.contains(it) }
            if (matchedLabel != null && !hasExclude) {
                val basePriority = when {
                    matchedLabel.contains("价税合计") || matchedLabel.contains("小写") -> 130
                    matchedLabel.contains("实付") || matchedLabel.contains("实收") || matchedLabel.contains("支付") ||
                        matchedLabel.contains("微信钱包") || matchedLabel.contains("云闪付") || matchedLabel.contains("amount paid") -> 126
                    matchedLabel.contains("应付") || matchedLabel.contains("应收") || matchedLabel.contains("结算") ||
                        matchedLabel.contains("总计") || matchedLabel.contains("合计") || matchedLabel.contains("total") -> 118
                    else -> 108
                }
                val idx = lower.indexOf(matchedLabel)
                val tail = line.substring(idx + matchedLabel.length)
                var foundOnSameLine = false

                DECIMAL_MONEY_REGEX.findAll(tail).forEach { m ->
                    addCandidate(m.groupValues[1], m.groupValues[2], basePriority)
                    foundOnSameLine = true
                }
                if (!foundOnSameLine) {
                    CURRENCY_INT_OR_DEC_REGEX.findAll(tail).forEach { m ->
                        addCandidate(m.groupValues[1], m.groupValues[2].takeIf { it.isNotEmpty() }, basePriority - 2)
                        foundOnSameLine = true
                    }
                }
                if (!foundOnSameLine) {
                    YUAN_SUFFIX_REGEX.findAll(tail).forEach { m ->
                        addCandidate(m.groupValues[1], m.groupValues[2].takeIf { it.isNotEmpty() }, basePriority - 3)
                        foundOnSameLine = true
                    }
                }
                // Check whole line if amount was printed to the left of label
                if (!foundOnSameLine) {
                    DECIMAL_MONEY_REGEX.findAll(line).forEach { m ->
                        addCandidate(m.groupValues[1], m.groupValues[2], basePriority - 5)
                        foundOnSameLine = true
                    }
                }
                // Multi-column curved paper fallback: check adjacent lines (i+1, i+2 if i+1 was item count, or standalone i-1)
                if (!foundOnSameLine) {
                    val neighborIndices = listOf(i + 1, i + 2, i - 1).filter { it in lines.indices }
                    for (nIdx in neighborIndices) {
                        val neighbor = lines[nIdx]
                        val neighborLower = neighbor.lowercase()
                        if (AMOUNT_EXCLUDE_CONTEXT.any { neighborLower.contains(it) }) continue
                        if (nIdx == i - 1 && AMOUNT_TIER1_LABELS.any { neighborLower.contains(it) }) continue
                        // For i - 1, only accept if it is a standalone decimal number (curved right-edge column)
                        if (nIdx == i - 1 && !neighbor.matches(Regex("""^[¥￥$]?\s*\d+\s*[.．]\s*\d{1,2}\s*元?$"""))) continue
                        var matchedNeighbor = false
                        DECIMAL_MONEY_REGEX.findAll(neighbor).forEach { m ->
                            addCandidate(m.groupValues[1], m.groupValues[2], basePriority - 7)
                            matchedNeighbor = true
                        }
                        if (!matchedNeighbor && nIdx > i) {
                            CURRENCY_INT_OR_DEC_REGEX.findAll(neighbor).forEach { m ->
                                addCandidate(m.groupValues[1], m.groupValues[2].takeIf { it.isNotEmpty() }, basePriority - 9)
                                matchedNeighbor = true
                            }
                        }
                        if (matchedNeighbor) break
                    }
                }
            }

            if (!hasExclude) {
                // Currency-prefixed numbers anywhere on receipt (e.g. WeChat/Alipay big hero "-¥128.50" or "¥88.00")
                CURRENCY_INT_OR_DEC_REGEX.findAll(line).forEach { m ->
                    val hasDec = m.groupValues[2].isNotEmpty()
                    addCandidate(m.groupValues[1], m.groupValues[2].takeIf { hasDec }, if (hasDec) 88 else 78)
                }
                YUAN_SUFFIX_REGEX.findAll(line).forEach { m ->
                    val hasDec = m.groupValues[2].isNotEmpty()
                    addCandidate(m.groupValues[1], m.groupValues[2].takeIf { hasDec }, if (hasDec) 80 else 70)
                }
            }
        }

        return candidates
            .sortedWith(compareByDescending<AmountCandidate> { it.score }.thenByDescending { it.value })
            .firstOrNull()
            ?.normalized
    }

    private fun extractDate(lines: List<String>, today: LocalDate): LocalDate? {
        for (line in lines) {
            DATE_CN_REGEX.find(line)?.let { m ->
                val d = toValidDate(m.groupValues[1], m.groupValues[2], m.groupValues[3], today)
                if (d != null) return d
            }
            DATE_STD_REGEX.find(line)?.let { m ->
                val d = toValidDate(m.groupValues[1], m.groupValues[2], m.groupValues[3], today)
                if (d != null) return d
            }
        }
        return null
    }

    private fun toValidDate(yStr: String, mStr: String, dStr: String, today: LocalDate): LocalDate? {
        val y = yStr.toIntOrNull() ?: return null
        val m = mStr.toIntOrNull() ?: return null
        val d = dStr.toIntOrNull() ?: return null
        if (y !in 2000..(today.year + 1) || m !in 1..12 || d !in 1..31) return null
        return runCatching { LocalDate.of(y, m, d) }.getOrNull()
    }

    private fun extractTime(lines: List<String>): String? {
        for (line in lines) {
            TIME_REGEX.find(line)?.let { m ->
                val h = m.groupValues[1].toIntOrNull() ?: return@let
                val min = m.groupValues[2].toIntOrNull() ?: return@let
                return "%02d:%02d".format(h, min)
            }
        }
        return null
    }

    private fun extractCounterparty(lines: List<String>): String? {
        for (i in lines.indices) {
            val line = lines[i]
            val matchedLabel = MERCHANT_LABELS.firstOrNull { line.contains(it) }
            if (matchedLabel != null) {
                val tail = line.substringAfter(matchedLabel)
                    .trimStart(':', '：', ' ', '-')
                    .substringBefore("纳税人")
                    .substringBefore("统一社会")
                    .trim()
                if (tail.length in 2..24 && tail.none { it == '¥' || it == '￥' }) {
                    return tail
                }
                if (tail.isEmpty() && i + 1 < lines.size) {
                    val next = lines[i + 1].trim()
                    if (next.length in 2..24 && MERCHANT_LABELS.none { next.contains(it) }) {
                        return next
                    }
                }
            }
        }
        // Fallback: check top 6 lines for a clean store / company title (e.g. "家友超市月兔广场店")
        for (line in lines.take(6)) {
            val cleaned = line.trim()
            if (cleaned.contains(':') || cleaned.contains('：')) continue
            if (STORE_SUFFIX_REGEX.matches(cleaned) && STORE_TITLE_EXCLUDE_WORDS.none { cleaned.contains(it) }) {
                return cleaned.take(24)
            }
        }
        return null
    }

    private fun detectAccount(rawText: String): String? = when {
        rawText.contains("微信支付") || rawText.contains("微信钱包") || rawText.contains("微信零钱") ||
            rawText.contains("微信付款") || rawText.contains("微信收款") || rawText.contains("WeChat Pay", ignoreCase = true) -> "微信"
        rawText.contains("支付宝") || rawText.contains("花呗") || rawText.contains("Alipay", ignoreCase = true) -> "支付宝"
        rawText.contains("信用卡") -> "信用卡"
        rawText.contains("对公") || rawText.contains("基本户") || rawText.contains("公户") -> "对公账户"
        rawText.contains("储蓄卡") || rawText.contains("借记卡") || rawText.contains("银联") || rawText.contains("银行卡") -> "银行卡"
        rawText.contains("现金") -> "现金"
        else -> null
    }

    private fun detectCategory(rawText: String, merchant: String?): String? {
        val text = "$rawText ${merchant.orEmpty()}"
        return when {
            listOf("餐饮", "饭店", "餐厅", "火锅", "咖啡", "奶茶", "美团外卖", "饿了么", "快餐", "酒楼", "烧烤").any { text.contains(it) } -> "餐饮"
            listOf("生鲜", "菜场", "买菜", "果蔬", "菜市场").any { text.contains(it) } -> "买菜"
            listOf("加油", "石化", "石油", "停车", "高速", "通行费", "打车", "滴滴", "出租车", "地铁", "高铁", "火车票", "机票", "客运").any { text.contains(it) } -> "交通"
            listOf("药房", "大药房", "医院", "门诊", "诊所", "卫生院", "医疗", "医保", "挂号").any { text.contains(it) } -> "医疗"
            listOf("物业", "电费", "水费", "燃气", "煤气", "供暖", "房租").any { text.contains(it) } -> "房租物业"
            listOf("话费", "宽带", "中国移动", "中国联通", "中国电信", "通信").any { text.contains(it) } -> "通讯"
            listOf("进货", "批发", "采购单", "入库单").any { text.contains(it) } -> "进货"
            listOf("超市", "百货", "商场", "便利店", "购物").any { text.contains(it) } -> "购物"
            else -> null
        }
    }
}
