package com.anatero.cmp.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection

/**
 * A language an app can switch to. The app makes its own list, `AppLanguage("it", "Italiano")`, and keeps anything
 * else it shows with a language (a flag, an icon, a font) in its own types. Names are written in their own language
 * so people can find theirs. Two languages are equal when all three properties are.
 *
 * @property code the language code, matching the `values-<code>` folder in the app's composeResources.
 * @property nativeName the language's name in that language.
 * @property rtl true when the language is written right to left.
 */
@Immutable
public class AppLanguage(
    public val code: String,
    public val nativeName: String,
    public val rtl: Boolean = false,
) {
    override fun equals(other: Any?): Boolean =
        other is AppLanguage && code == other.code && nativeName == other.nativeName && rtl == other.rtl

    override fun hashCode(): Int = (code.hashCode() * 31 + nativeName.hashCode()) * 31 + rtl.hashCode()

    override fun toString(): String = "AppLanguage($code)"

    /** How to pick one of the app's languages from a saved choice and the device. */
    public companion object {
        /**
         * The [saved] choice, else the [device] language, when it is one of [languages], else [fallback]. [device] is
         * by default the language the device is set to, never one picked in the app, even after a restart.
         * Each is a language code or a whole tag ("pt-BR", "en_US", "zh-Hans"), in any case: only the language counts.
         * Old Java says "iw" for Hebrew, so "iw" counts as "he".
         */
        public fun resolve(
            saved: String?,
            device: String = deviceLanguage,
            languages: List<AppLanguage>,
            fallback: AppLanguage,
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
 * own setting, never the language picked in the app, so an app can pick a flag with it: the British one for English
 * in the UK, say.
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
 * On web, a font for a script the browser canvas can't draw (Hebrew, Arabic, Devanagari, Chinese, Japanese…), to set
 * on all text in the theme; characters it lacks, like Latin in Hebrew text, fall back to the default font. Elsewhere
 * the system fonts cover every script, so it is always null there and [readBytes] is never called.
 *
 * The app ships the font: [path] names it, usually its path in the app's own composeResources, and [readBytes] reads
 * it (`{ Res.readBytes(it) }`). Pass a null [path] for a language that needs no font of its own. A variable font gets
 * real Normal to Bold weights from its weight axis, not its thinnest. Each font is read once and kept for the session.
 * Null until it is loaded, and null when it can't be read (a console warning says why).
 */
@Composable
public expect fun rememberScriptFamily(path: String?, readBytes: suspend (path: String) -> ByteArray): FontFamily?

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
