package com.example.huangli.ui.i18n

import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.example.huangli.domain.model.AppLanguage
import java.util.Locale

enum class ResolvedLanguage {
    ZH_HANS,
    ZH_HANT,
    EN,
}

val LocalAppLanguage = compositionLocalOf { ResolvedLanguage.ZH_HANS }

fun systemDefaultLocales(): List<Locale> {
    return runCatching {
        val localeList = Resources.getSystem().configuration.locales
        if (!localeList.isEmpty) {
            List(localeList.size()) { idx -> localeList[idx] }
        } else {
            listOf(Locale.getDefault())
        }
    }.getOrElse { listOf(Locale.getDefault()) }
}

fun systemDefaultLocale(): Locale = systemDefaultLocales().firstOrNull() ?: Locale.getDefault()

private fun matchSingleLocale(locale: Locale): ResolvedLanguage? {
    val lang = locale.language.lowercase(Locale.ROOT)
    val script = locale.script.lowercase(Locale.ROOT)
    val country = locale.country.uppercase(Locale.ROOT)
    return when {
        lang in setOf("zh", "yue", "wuu", "nan") -> when {
            script == "hans" -> ResolvedLanguage.ZH_HANS
            script == "hant" -> ResolvedLanguage.ZH_HANT
            // 粤语/闽南语在港澳及东南亚（马新泰菲印尼越等）传统通胜用户中普遍使用繁体
            lang in setOf("yue", "nan") && country != "CN" -> ResolvedLanguage.ZH_HANT
            // 未显式指定 Hans 时：仅中国大陆(CN)与新加坡(SG)默认简体，港澳台及东南亚/海外华人地区默认繁体
            country in setOf("CN", "SG") -> ResolvedLanguage.ZH_HANS
            else -> ResolvedLanguage.ZH_HANT
        }
        lang == "en" -> ResolvedLanguage.EN
        else -> null
    }
}

fun AppLanguage.resolveFromList(systemLocales: List<Locale>): ResolvedLanguage = when (this) {
    AppLanguage.SIMPLIFIED_CHINESE -> ResolvedLanguage.ZH_HANS
    AppLanguage.TRADITIONAL_CHINESE -> ResolvedLanguage.ZH_HANT
    AppLanguage.ENGLISH -> ResolvedLanguage.EN
    AppLanguage.SYSTEM -> {
        // Walk the user's ordered system language list (e.g. [ms-MY, zh-MY] -> picks zh-MY -> ZH_HANS!)
        systemLocales.firstNotNullOfOrNull(::matchSingleLocale) ?: ResolvedLanguage.EN
    }
}

fun AppLanguage.resolve(systemLocale: Locale): ResolvedLanguage =
    resolveFromList(listOf(systemLocale))

fun AppLanguage.resolveAuto(): ResolvedLanguage =
    resolveFromList(systemDefaultLocales())

fun ResolvedLanguage.toJavaLocale(): Locale = when (this) {
    ResolvedLanguage.ZH_HANS -> Locale.SIMPLIFIED_CHINESE
    ResolvedLanguage.ZH_HANT -> Locale.TRADITIONAL_CHINESE
    ResolvedLanguage.EN -> Locale.ENGLISH
}

@Composable
fun ProvideAppLanguage(
    appLanguage: AppLanguage,
    content: @Composable () -> Unit,
) {
    val baseConfig = LocalConfiguration.current
    val baseContext = LocalContext.current
    val resolved = remember(appLanguage, baseConfig) {
        appLanguage.resolveAuto()
    }
    val targetLocale = resolved.toJavaLocale()
    val localizedConfig = remember(baseConfig, targetLocale) {
        Configuration(baseConfig).apply { setLocale(targetLocale) }
    }
    val localizedContext = remember(baseContext, localizedConfig) {
        val configContext = baseContext.createConfigurationContext(localizedConfig)
        object : ContextWrapper(baseContext) {
            override fun getResources(): Resources = configContext.resources
        }
    }
    CompositionLocalProvider(
        LocalAppLanguage provides resolved,
        LocalConfiguration provides localizedConfig,
        LocalContext provides localizedContext,
        content = content,
    )
}

fun trLang(
    lang: ResolvedLanguage,
    zhHans: String,
    en: String,
    zhHant: String? = null,
): String = when (lang) {
    ResolvedLanguage.ZH_HANS -> zhHans
    ResolvedLanguage.ZH_HANT -> zhHant ?: ZhHantConverter.convert(zhHans)
    ResolvedLanguage.EN -> en
}

@Composable
@ReadOnlyComposable
fun tr(
    zhHans: String,
    en: String,
    zhHant: String? = null,
): String = trLang(LocalAppLanguage.current, zhHans, en, zhHant)
