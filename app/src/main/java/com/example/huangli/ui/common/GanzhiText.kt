package com.example.huangli.ui.common

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import com.example.huangli.ui.i18n.AppLocalization
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import com.example.huangli.ui.i18n.ZhHantConverter

enum class GanzhiElement {
    WOOD,
    FIRE,
    EARTH,
    METAL,
    WATER,
}

/** 只识别十天干、十二地支，普通说明文字不会被误着色。 */
fun ganzhiElementOf(symbol: Char): GanzhiElement? = when (symbol) {
    '甲', '乙', '寅', '卯' -> GanzhiElement.WOOD
    '丙', '丁', '巳', '午' -> GanzhiElement.FIRE
    '戊', '己', '辰', '戌', '丑', '未' -> GanzhiElement.EARTH
    '庚', '辛', '申', '酉' -> GanzhiElement.METAL
    '壬', '癸', '子', '亥' -> GanzhiElement.WATER
    else -> null
}

private fun elementColor(element: GanzhiElement, dark: Boolean): Color = when (element) {
    GanzhiElement.WOOD -> if (dark) Color(0xFF61D77E) else Color(0xFF197A36)
    GanzhiElement.FIRE -> if (dark) Color(0xFFFF887C) else Color(0xFFC13F32)
    // 土用棕橙色，金用金黄色，避免两个五行看起来一样。
    GanzhiElement.EARTH -> if (dark) Color(0xFFC9956C) else Color(0xFF795548)
    //GanzhiElement.EARTH -> if (dark) Color(0xFFE2A36E) else Color(0xFF965627)
    GanzhiElement.METAL -> if (dark) Color(0xFFFFD54F) else Color(0xFFA87500)
    GanzhiElement.WATER -> if (dark) Color(0xFF82AFFF) else Color(0xFF275AC7)
}

@Composable
fun fiveElementColor(symbol: String): Color {
    val element = symbol.firstNotNullOfOrNull(::ganzhiElementOf)
        ?: return MaterialTheme.colorScheme.onSurface
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return elementColor(element, dark)
}

/**
 * 排盘干支字样显示规则：
 * - 简体中文（ZH_HANS）与英文（EN）保留天干地支汉字本字，不转为拼音；
 * - 繁体中文（ZH_HANT）走自然繁化转换（干支本字保持原样，附带词条自然转繁）。
 */
fun formatBaziGlyph(text: String, lang: ResolvedLanguage): String = when (lang) {
    ResolvedLanguage.ZH_HANT -> ZhHantConverter.convert(text)
    ResolvedLanguage.ZH_HANS, ResolvedLanguage.EN -> text
}

/**
 * 专用于排盘天干、地支、日主圆章等核心干支汉字展示：
 * 英文模式下不转拼音，繁体模式下自然繁化。
 */
@Composable
fun BaziGlyphText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = false,
    maxLines: Int = 1,
    style: androidx.compose.ui.text.TextStyle = LocalTextStyle.current,
) {
    val lang = LocalAppLanguage.current
    val normalColor = if (color == Color.Unspecified) LocalContentColor.current else color
    Text(
        text = formatBaziGlyph(text, lang),
        modifier = modifier,
        color = normalColor,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        style = style,
    )
}

/**
 * 给一句文字里的每一个干支字分别按五行着色。
 * 可安全用于“2026年 丙午”这类混合文案，非干支文字仍使用调用处传入的普通颜色。
 * 当 preserveGanzhiInEnglish = true 时，英文模式下保留干支汉字本字并按五行着色，繁体自然转换。
 */
@Composable
fun GanzhiText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    style: androidx.compose.ui.text.TextStyle = LocalTextStyle.current,
    preserveGanzhiInEnglish: Boolean = false,
) {
    val lang = LocalAppLanguage.current
    val displayText = if (preserveGanzhiInEnglish) {
        formatBaziGlyph(text, lang)
    } else {
        AppLocalization.localize(text, lang)
    }
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val normalColor = if (color == Color.Unspecified) LocalContentColor.current else color
    val coloredText = buildAnnotatedString {
        displayText.forEach { symbol ->
            val element = ganzhiElementOf(symbol)
            if (element == null) {
                append(symbol)
            } else {
                withStyle(SpanStyle(color = elementColor(element, dark))) { append(symbol) }
            }
        }
    }
    Text(
        text = coloredText,
        modifier = modifier,
        color = normalColor,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        style = style,
    )
}
