package com.example.huangli.ui.widget

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.huangli.domain.model.WidgetVisualTheme
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import com.example.huangli.widget.WidgetLayoutKind
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

internal data class PreviewThemeColors(
    val swatchColor: Color,
    val cardBrush: Brush,
    val cardBorder: Color,
    val accentBrush: Brush,
    val bodyPrimary: Color,
    val bodySecondary: Color,
    val accentText: Color,
    val pillBg: Color,
    val pillText: Color,
)

internal fun WidgetVisualTheme.previewColors(): PreviewThemeColors = when (this) {
    WidgetVisualTheme.VERMILION_GOLD -> PreviewThemeColors(
        swatchColor = Color(0xFF9A1F24),
        cardBrush = Brush.linearGradient(listOf(Color(0xFFFFFDF7), Color(0xFFF7EFE2))),
        cardBorder = Color(0xFFDFCCA8),
        accentBrush = Brush.verticalGradient(listOf(Color(0xFF9A1F24), Color(0xFF751318))),
        bodyPrimary = Color(0xFF28201C),
        bodySecondary = Color(0xFF63544B),
        accentText = Color(0xFF8E1B20),
        pillBg = Color(0x188E1B20),
        pillText = Color(0xFF8E1B20),
    )
    WidgetVisualTheme.OBSIDIAN_GOLD -> PreviewThemeColors(
        swatchColor = Color(0xFF232732),
        cardBrush = Brush.linearGradient(listOf(Color(0xFF171A22), Color(0xFF232834))),
        cardBorder = Color(0x77DFBE78),
        accentBrush = Brush.verticalGradient(listOf(Color(0xFF2D3240), Color(0xFF1E222B))),
        bodyPrimary = Color(0xFFF5EFE3),
        bodySecondary = Color(0xFFB8AFA0),
        accentText = Color(0xFFE8C478),
        pillBg = Color(0x2EFFDF9E),
        pillText = Color(0xFFFFE5AD),
    )
    WidgetVisualTheme.CELADON_JADE -> PreviewThemeColors(
        swatchColor = Color(0xFF24655E),
        cardBrush = Brush.linearGradient(listOf(Color(0xFFF6FBF9), Color(0xFFEAF3F0))),
        cardBorder = Color(0xFFB7D4CC),
        accentBrush = Brush.verticalGradient(listOf(Color(0xFF296B64), Color(0xFF1B4D48))),
        bodyPrimary = Color(0xFF1E2D2B),
        bodySecondary = Color(0xFF526965),
        accentText = Color(0xFF1D5A54),
        pillBg = Color(0x1A1D5A54),
        pillText = Color(0xFF1D5A54),
    )
    WidgetVisualTheme.FROSTED_GLASS -> PreviewThemeColors(
        swatchColor = Color(0xFF4A5B73),
        cardBrush = Brush.linearGradient(listOf(Color(0xCC202A3A), Color(0xB82D3B50))),
        cardBorder = Color(0x88FFFFFF),
        accentBrush = Brush.verticalGradient(listOf(Color(0x44FFFFFF), Color(0x24FFFFFF))),
        bodyPrimary = Color(0xFFFFFFFF),
        bodySecondary = Color(0xFFDCE3EE),
        accentText = Color(0xFFFFE094),
        pillBg = Color(0x33FFFFFF),
        pillText = Color(0xFFFFF0C4),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetPinHelperDialog(
    currentTheme: WidgetVisualTheme,
    onSelectTheme: (WidgetVisualTheme) -> Unit,
    wasBlockedBySystem: Boolean,
    onRequestPinKind: (WidgetLayoutKind) -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onGoHomeScreen: () -> Unit,
    onDismiss: () -> Unit,
) {
    val romGuide = remember { resolveRomWidgetGuide() }
    val isVivoOrHuawei = remember { isManualOnlyRom() }
    val todayNum = remember { LocalDate.now(ZoneId.of("Asia/Shanghai")).dayOfMonth.toString() }
    var selectedKind by remember { mutableStateOf(WidgetLayoutKind.CLASSIC_4X2) }
    var showGuideExpanded by remember(wasBlockedBySystem) { mutableStateOf(wasBlockedBySystem) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "桌面小组件样式库",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "切换配色会实时同步到桌面已添加的所有小组件",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // 1. 4 Color Themes Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("配色主题", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WidgetVisualTheme.entries.forEach { theme ->
                            val selected = currentTheme == theme
                            val p = theme.previewColors()
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectTheme(theme) },
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(p.swatchColor)
                                            .border(1.5.dp, Color(0xFFE6C98F), CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                    Text(
                                        text = theme.shortName,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. 3 Widget Layout Styles Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("组件规格与版式", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        WidgetLayoutKind.entries.forEach { kind ->
                            val isSelected = selectedKind == kind
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedKind = kind },
                            ) {
                                Text(
                                    text = "${kind.displayTitle} ${kind.gridBadge}",
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = selectedKind.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // 3. High-Fidelity Live Preview
                LiveWidgetPreview(
                    kind = selectedKind,
                    theme = currentTheme,
                    dayNumber = todayNum,
                )

                // Primary Add Action for Selected Kind
                Button(
                    onClick = { onRequestPinKind(selectedKind) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("添加「${selectedKind.displayTitle}」到桌面", fontWeight = FontWeight.Bold)
                }

                // 4. OEM / vivo Manual Guide Section
                if (wasBlockedBySystem || showGuideExpanded) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Text(
                                text = if (isVivoOrHuawei) {
                                    "vivo / 华为系统需从桌面组件库拖入（组件库内左右滑动即可任选 4×2、2×2、4×3 三种尺寸）："
                                } else {
                                    "桌面手动添加 / 权限开启说明（组件库内支持 4×2、2×2、4×3 三种版式）："
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "1. 在桌面长按「每日黄历」应用图标 → 点击「原子组件 / 小组件」→ 左右滑动挑选喜欢的尺寸添加。",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = romGuide,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (!isVivoOrHuawei) {
                                    OutlinedButton(
                                        onClick = onOpenPermissionSettings,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text("开启桌面权限")
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        onDismiss()
                                        onGoHomeScreen()
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("去手机桌面添加")
                                }
                            }
                        }
                    }
                } else {
                    TextButton(
                        onClick = { showGuideExpanded = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text("添加不上？查看 vivo / 小米 / 华为桌面添加步骤")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("完成")
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveWidgetPreview(
    kind: WidgetLayoutKind,
    theme: WidgetVisualTheme,
    dayNumber: String,
) {
    val p = theme.previewColors()
    val isEn = LocalAppLanguage.current == ResolvedLanguage.EN
    when (kind) {
        WidgetLayoutKind.CLASSIC_4X2 -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(20.dp))
                    .background(p.cardBrush)
                    .border(1.dp, p.cardBorder, RoundedCornerShape(20.dp)),
            ) {
                Column(
                    modifier = Modifier
                        .width(96.dp)
                        .fillMaxHeight()
                        .background(p.accentBrush)
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x33FFE29A))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    ) {
                        androidx.compose.material3.Text(
                            text = if (isEn) "Bing-Wu Yr" else "丙午年",
                            color = Color(0xFFFFE7AD),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Text(dayNumber, color = Color(0xFFFFFBF0), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    if (isEn) {
                        androidx.compose.material3.Text(
                            text = "Lunar M10·D26",
                            color = Color(0xFFFFF8EA),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    } else {
                        Text(
                            text = "十月廿六",
                            color = Color(0xFFFFF8EA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Text(
                        text = "12.04 周五",
                        color = Color(0xFFFFDFA0),
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 11.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isEn) {
                            androidx.compose.material3.Text(
                                text = "Ji-Hai · Ren-Zi Day",
                                color = p.bodySecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Text(
                                text = "己亥月 · 壬子日",
                                color = p.bodySecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            PreviewPill("+记事", p)
                            PreviewPill("+记账", p)
                        }
                    }
                    PreviewYiJiRow(isYi = true, text = "祈福 · 出行 · 会亲友 · 嫁娶", p = p, isEn = isEn)
                    PreviewYiJiRow(isYi = false, text = "动土 · 破土 · 开市", p = p, isEn = isEn)
                    Text(
                        text = "✦ 喜神正南 · 财神正南",
                        color = p.accentText,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        WidgetLayoutKind.SQUARE_2X2 -> {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier
                        .width(178.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(p.cardBrush)
                        .border(1.dp, p.cardBorder, RoundedCornerShape(20.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.accentBrush)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "12月 · 周五",
                            color = Color(0xFFFFF6E2),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "壬子日",
                            color = Color(0xFFFFE7AD),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(dayNumber, color = p.accentText, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        if (isEn) {
                            androidx.compose.material3.Text(
                                text = "Lunar M10 · D26",
                                color = p.bodyPrimary,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        } else {
                            Text("农历十月廿六", color = p.bodyPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                        PreviewYiJiRow(isYi = true, text = "祈福 · 出行", p = p, isEn = isEn)
                        PreviewYiJiRow(isYi = false, text = "动土 · 开市", p = p, isEn = isEn)
                    }
                }
            }
        }
        WidgetLayoutKind.SCHEDULE_4X3 -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(p.cardBrush)
                    .border(1.dp, p.cardBorder, RoundedCornerShape(20.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(p.accentBrush)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(dayNumber, color = Color(0xFFFFFBF0), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Column(modifier = Modifier.weight(1f)) {
                            if (isEn) {
                                androidx.compose.material3.Text(
                                    text = "Lunar M10 D26 · Ren-Zi Day",
                                    color = Color(0xFFFFF8EA),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } else {
                                Text(
                                    text = "农历十月廿六 · 壬子日",
                                    color = Color(0xFFFFF8EA),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "喜神南 · 财神南",
                                color = Color(0xFFFFE2A3),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    PreviewPill("+ 记事", p)
                }
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    PreviewYiJiRow(isYi = true, text = "祈福 · 出行 · 会亲友 · 嫁娶 · 移徙", p = p, isEn = isEn)
                    PreviewYiJiRow(isYi = false, text = "动土 · 破土 · 安葬 · 开市", p = p, isEn = isEn)
                    HorizontalDivider(color = p.cardBorder.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "今日日程与吉时",
                            color = p.accentText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "吉时：子 丑 卯 午",
                            color = p.bodySecondary,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Text(
                        text = "📌 09:00 提交月度计划与账单核对",
                        color = p.bodyPrimary,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewPill(label: String, p: PreviewThemeColors) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(p.pillBg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = label,
            color = p.pillText,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun PreviewYiJiRow(isYi: Boolean, text: String, p: PreviewThemeColors, isEn: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(if (isYi) Color(0xFF237A49) else Color(0xFFA62B2B))
                .padding(horizontal = 5.dp, vertical = 0.5.dp),
        ) {
            if (isEn) {
                androidx.compose.material3.Text(
                    text = if (isYi) "Good" else "Avoid",
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            } else {
                Text(
                    text = if (isYi) "宜" else "忌",
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        Text(
            text = text,
            color = if (isYi) p.bodyPrimary else p.bodySecondary,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun isManualOnlyRom(): Boolean {
    val m = Build.MANUFACTURER.orEmpty().lowercase(Locale.ROOT)
    return "vivo" in m || "iqoo" in m || "huawei" in m || "honor" in m
}

private fun resolveRomWidgetGuide(): String {
    val m = Build.MANUFACTURER.orEmpty().lowercase(Locale.ROOT)
    return when {
        "xiaomi" in m || "redmi" in m || "poco" in m ->
            "2. 小米/Redmi：双指捏合桌面空白处 → 点击底部「添加小部件」→ 搜索「每日黄历」左右滑选样式。"
        "huawei" in m || "honor" in m ->
            "2. 华为/荣耀：双指捏合桌面空白处 → 点击底部「窗口小工具 / 卡片」→ 找到「每日黄历」选样式添加。"
        "oppo" in m || "realme" in m || "oneplus" in m ->
            "2. OPPO/一加：长按桌面空白处 → 点击底部「卡片 / 插件」→ 找到「每日黄历」选样式添加。"
        "vivo" in m || "iqoo" in m ->
            "2. vivo/iQOO：长按桌面空白处 → 点击「原子组件」→ 找到「每日黄历」左右滑动任选 4×2 / 2×2 / 4×3 拖到桌面。"
        else ->
            "2. 或长按手机桌面空白处 → 点击「小组件 / 微件」→ 找到「每日黄历」任选尺寸拖动到桌面。"
    }
}
