package com.example.huangli.ui.ledger

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoucherOcrParserTest {

    @Test
    fun `parses Chinese electronic VAT invoice number amount date and seller while ignoring tax ID`() {
        val raw = """
            电子发票（普通发票）
            发票号码：24312000000189234120
            开票日期：2026年12月04日
            购买方名称：个人
            销售方名称：深圳市山姆百货有限公司
            统一社会信用代码/纳税人识别号：91440300MA5FX9821Q
            项目名称  数量  单价  金额  税额
            有机鲜奶   2   29.90  59.80  5.38
            合计  ¥59.80  ¥5.38
            价税合计（小写） ¥65.18
        """.trimIndent()

        val res = VoucherOcrParser.parse(raw, today = LocalDate.of(2026, 12, 4))
        assertEquals("24312000000189234120", res.primaryVoucherNo)
        assertEquals("65.18", res.amountText)
        assertEquals(LocalDate.of(2026, 12, 4), res.date)
        assertEquals("深圳市山姆百货有限公司", res.counterparty)
        assertEquals("购物", res.suggestedCategory)
        assertTrue("Tax ID should not outrank invoice number", res.primaryVoucherNo != "91440300MA5FX9821Q")
    }

    @Test
    fun `parses WeChat Pay multi-line transaction slip with next-line order ID`() {
        val raw = """
            海底捞火锅（中心城店）
            -¥328.50
            支付成功
            支付方式  微信支付
            支付时间  2026-12-03 19:42:15
            交易单号
            4200002389202612039876543210
            商户单号
            MCH20261203001928
        """.trimIndent()

        val res = VoucherOcrParser.parse(raw, today = LocalDate.of(2026, 12, 4))
        assertEquals("328.5", res.amountText)
        assertEquals("4200002389202612039876543210", res.primaryVoucherNo)
        assertTrue(res.candidateVouchers.contains("MCH20261203001928"))
        assertEquals(LocalDate.of(2026, 12, 3), res.date)
        assertEquals("19:42", res.timeText)
        assertEquals("微信", res.suggestedAccount)
        assertEquals("餐饮", res.suggestedCategory)
    }

    @Test
    fun `parses warehouse delivery voucher with discount and paid amount`() {
        val raw = """
            送货单
            单据编号: CK-20261204-0089
            客户电话: 13800138000
            原价: 1500.00元
            优惠减免: 120.00元
            实付金额: 1,380.00元
            收款方式: 支付宝
        """.trimIndent()

        val res = VoucherOcrParser.parse(raw, today = LocalDate.of(2026, 12, 4))
        assertEquals("CK-20261204-0089", res.primaryVoucherNo)
        assertEquals("1380", res.amountText)
        assertEquals("支付宝", res.suggestedAccount)
        assertTrue("Mobile phone number must be excluded", "13800138000" !in res.candidateVouchers)
    }

    @Test
    fun `parses English receipt invoice number and grand total`() {
        val raw = """
            RECEIPT
            Invoice No: INV-2026-77412
            Date: 2026/12/04 09:15
            Subtotal $42.00
            Grand Total $45.36
        """.trimIndent()

        val res = VoucherOcrParser.parse(raw, today = LocalDate.of(2026, 12, 4))
        assertEquals("INV-2026-77412", res.primaryVoucherNo)
        assertEquals("45.36", res.amountText)
        assertEquals(LocalDate.of(2026, 12, 4), res.date)
        assertEquals("09:15", res.timeText)
    }

    @Test
    fun `parses Jiayou Supermarket thermal receipt with spaced decimals hotline and multi-column total`() {
        val raw = """
            家友超市月兔广场店
            服务热线: 0793-2969816
            销售票号:1122612040282  收银员:1009
            销售时间:2026-12-04 19:39:12  店号:01001
            商品代码  数量  单价  金额
            康乐山鸡蛋
            0165653  1  7. 9  7. 90
            桃酥/老婆饼//玉米糖9. 9元
            0148151  0. 242  19. 8  4. 80
            蔓越莓切片吐司
            0028637  1  9. 8  9. 80
            中粮特价一
            0209869  1. 08  13. 8  14. 90
            莲藕
            0005058  0. 768  6. 37  4. 89
            合计:  5  42. 29
            其中 微信钱包: 42. 29
            交易单号: 4200003259202612043085170912
            优惠金额:1. 22
            发票十五日内开具有效
            欢迎您再次光临!
        """.trimIndent()

        val res = VoucherOcrParser.parse(raw, today = LocalDate.of(2026, 12, 4))
        assertEquals("42.29", res.amountText)
        assertEquals("4200003259202612043085170912", res.primaryVoucherNo)
        assertTrue("Sales receipt number must also be in candidate chips", "1122612040282" in res.candidateVouchers)
        assertTrue("Service hotline must not be picked as voucher number", "0793-2969816" !in res.candidateVouchers)
        assertEquals(LocalDate.of(2026, 12, 4), res.date)
        assertEquals("19:39", res.timeText)
        assertEquals("家友超市月兔广场店", res.counterparty)
        assertEquals("微信", res.suggestedAccount)
        assertEquals("购物", res.suggestedCategory)
    }

    @Test
    fun `parses curved thermal receipt even if right-column total drifts onto adjacent line`() {
        val raw = """
            家友超市月兔广场店
            销售票号：1122612040282
            销售时间：2026-12-04 19：39：12
            42. 29
            合计：
            5
            优惠金额：1. 22
        """.trimIndent()

        val res = VoucherOcrParser.parse(raw, today = LocalDate.of(2026, 12, 4))
        assertEquals("42.29", res.amountText)
        assertEquals("1122612040282", res.primaryVoucherNo)
        assertEquals(LocalDate.of(2026, 12, 4), res.date)
        assertEquals("19:39", res.timeText)
        assertEquals("家友超市月兔广场店", res.counterparty)
    }
}
