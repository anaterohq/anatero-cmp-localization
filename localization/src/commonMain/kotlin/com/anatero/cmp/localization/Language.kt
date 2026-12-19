package com.anatero.cmp.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection
import com.anatero.cmp.localization.resources.Res
import com.anatero.cmp.localization.resources.flag_br
import com.anatero.cmp.localization.resources.flag_cn
import com.anatero.cmp.localization.resources.flag_de
import com.anatero.cmp.localization.resources.flag_es
import com.anatero.cmp.localization.resources.flag_fr
import com.anatero.cmp.localization.resources.flag_gb
import com.anatero.cmp.localization.resources.flag_il
import com.anatero.cmp.localization.resources.flag_in
import com.anatero.cmp.localization.resources.flag_jp
import com.anatero.cmp.localization.resources.flag_nl
import com.anatero.cmp.localization.resources.flag_pt
import com.anatero.cmp.localization.resources.flag_sa
import com.anatero.cmp.localization.resources.flag_us
import org.jetbrains.compose.resources.DrawableResource

/**
 * A language an app can switch to. This library ships eleven, in [entries], each with a flag and, where the web needs
 * them, fonts; an app adds its own by making one, with a flag from its own resources:
 * `AppLanguage("it", "Italiano", Res.drawable.flag_it)`. Names are written in their own language so people can find
 * theirs. Two languages are equal when all four properties are.
 *
 * @property code the language code, matching the `values-<code>` folder in composeResources.
 * @property nativeName the language's name in that language.
 * @property flag a flag for the language. [flagIn] picks one for a region.
 * @property rtl true when the language is written right to left.
 */
@Immutable
public class AppLanguage(
    public val code: String,
    public val nativeName: String,
    public val flag: DrawableResource,
    public val rtl: Boolean = false,
) {
    /**
     * The flag to show someone in [region] (an ISO 3166 code such as "GB", any case): their own country's where it
     * speaks this language and has its own flag here, so [EN] shows the British flag in the UK and [PT] the
     * Portuguese one in Portugal. Anywhere else, and when [region] is null, [flag]. Pass [deviceRegion].
     */
    public fun flagIn(region: String?): DrawableResource = when (this to region?.uppercase()) {
        EN to "GB" -> Res.drawable.flag_gb
        PT to "PT" -> Res.drawable.flag_pt
        else -> flag
    }

    override fun equals(other: Any?): Boolean =
        other is AppLanguage && code == other.code && nativeName == other.nativeName && flag == other.flag && rtl == other.rtl

    override fun hashCode(): Int = ((code.hashCode() * 31 + nativeName.hashCode()) * 31 + flag.hashCode()) * 31 + rtl.hashCode()

    override fun toString(): String = "AppLanguage($code)"

    /** The languages this library ships, and how to pick one from a saved choice and the device. */
    public companion object {
        /** English. */
        public val EN: AppLanguage = AppLanguage("en", "English", Res.drawable.flag_us)

        /** Spanish. */
        public val ES: AppLanguage = AppLanguage("es", "Español", Res.drawable.flag_es)

        /** French. */
        public val FR: AppLanguage = AppLanguage("fr", "Français", Res.drawable.flag_fr)

        /** German. */
        public val DE: AppLanguage = AppLanguage("de", "Deutsch", Res.drawable.flag_de)

        /** Dutch. */
        public val NL: AppLanguage = AppLanguage("nl", "Nederlands", Res.drawable.flag_nl)

        /** Portuguese. */
        public val PT: AppLanguage = AppLanguage("pt", "Português", Res.drawable.flag_br)

        /** Chinese, simplified. */
        public val ZH: AppLanguage = AppLanguage("zh", "中文", Res.drawable.flag_cn)

        /** Japanese. */
        public val JA: AppLanguage = AppLanguage("ja", "日本語", Res.drawable.flag_jp)

        /** Hindi. */
        public val HI: AppLanguage = AppLanguage("hi", "हिन्दी", Res.drawable.flag_in)

        /** Arabic, right to left. */
        public val AR: AppLanguage = AppLanguage("ar", "العربية", Res.drawable.flag_sa, rtl = true)

        /** Hebrew, right to left. */
        public val HE: AppLanguage = AppLanguage("he", "עברית", Res.drawable.flag_il, rtl = true)

        /** Every language this library ships, in menu order. An app that ships others passes its own list. */
        public val entries: List<AppLanguage> = listOf(EN, ES, FR, DE, NL, PT, ZH, JA, HI, AR, HE)

        /**
         * The [saved] choice, else the [device] language, when it is one of [languages], else [fallback]. [device] is
         * by default the language the device is set to, never one picked in the app, even after a restart.
         * Each is a language code or a whole tag ("pt-BR", "en_US", "zh-Hans"), in any case: only the language counts.
         * Old Java says "iw" for Hebrew, so "iw" counts as "he".
         */
        public fun resolve(
            saved: String?,
            device: String = deviceLanguage,
            languages: List<AppLanguage> = entries,
            fallback: AppLanguage = EN,
        ): AppLanguage = find(saved, languages) ?: find(device, languages) ?: fallback

        private fun find(tag: String?, languages: List<AppLanguage>): AppLanguage? {
            val language = tag?.substringBefore('-')?.substringBefore('_')?.trim()?.lowercase() ?: return null
            val code = if (language == "iw") "he" else language
            return languages.firstOrNull { it.code.lowercase() == code }
        }
    }
}

/**
 * The country the device is set to, as an ISO 3166 code such as "GB", or null when it has none. It is the person's
 * own setting, never the language picked in the app, so it can choose a flag with [AppLanguage.flagIn].
 */
public expect val deviceRegion: String?

/** The language the device is set to, as a language tag, never the one picked in the app. */
internal expect val deviceLanguage: String

/** The region in a BCP 47 language tag ("en-GB", "zh-Hans-CN"), or null when the tag names none. */
internal fun regionOf(tag: String): String? =
    tag.split('-', '_').drop(1).firstOrNull { it.length == 2 && it.all(Char::isLetter) || it.length == 3 && it.all(Char::isDigit) }
        ?.uppercase()

/** The locale Compose resources read now, as a language tag. */
@Composable
public expect fun appLocale(): String

/** Makes Compose resources read [value], or the device locale when it is null, on each platform. */
@Composable
internal expect fun provideAppLocale(value: String?): ProvidedValue<*>

/**
 * The font for a language's own script where the platform has none (web), to set on all text in the theme.
 * Characters it lacks, like Latin in Hebrew text, fall back to the default font. Null until loaded,
 * and null where the system fonts cover every script. Only the languages in [AppLanguage.entries] have one: an app
 * that adds a language in another script gives the theme its own font for it on web.
 */
@Composable
public expect fun rememberScriptFamily(language: AppLanguage): FontFamily?

/**
 * Everything inside speaks [language]: strings, and right-to-left layout when [AppLanguage.rtl] is true.
 * Changing it recomposes the whole tree so every string is read again.
 */
@Composable
public fun ProvideLanguage(language: AppLanguage, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        provideAppLocale(language.code),
        LocalLayoutDirection provides if (language.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        key(language) { content() }
    }
}
