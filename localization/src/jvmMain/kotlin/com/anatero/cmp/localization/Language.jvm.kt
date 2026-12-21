package com.anatero.cmp.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import java.util.Locale

private val LocalLocale = staticCompositionLocalOf { Locale.getDefault().toString() }

internal fun deviceLocale(
    language: String? = System.getProperty("user.language"),
    country: String? = System.getProperty("user.country"),
): Locale = Locale.forLanguageTag(listOfNotNull(language, country).filter { it.isNotEmpty() }.joinToString("-"))

@Composable
public actual fun appLocale(): String = LocalLocale.current

@Composable
internal actual fun provideAppLocale(value: String?): ProvidedValue<*> {
    val locale = remember(value) {
        (if (value == null) deviceLocale() else Locale.forLanguageTag(value)).also(Locale::setDefault)
    }
    return LocalLocale.provides(locale.toString())
}

@Composable
public actual fun rememberScriptFamily(path: String?, readBytes: suspend (path: String) -> ByteArray): FontFamily? = null

public actual val deviceRegion: String? = System.getProperty("user.country")?.ifEmpty { null }

internal actual val deviceLanguage: String
    get() = deviceLocale().toLanguageTag()
