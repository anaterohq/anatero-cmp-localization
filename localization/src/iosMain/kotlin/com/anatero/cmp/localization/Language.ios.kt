package com.anatero.cmp.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleCountryCode
import platform.Foundation.NSUserDefaults
import platform.Foundation.currentLocale
import platform.Foundation.preferredLanguages

private const val LANGUAGES_KEY = "AppleLanguages"

private val deviceLocale: String = NSUserDefaults.standardUserDefaults.let { defaults ->
    val override = NSBundle.mainBundle.bundleIdentifier
        ?.let { defaults.persistentDomainForName(it)?.get(LANGUAGES_KEY) }
    if (override != null) defaults.removeObjectForKey(LANGUAGES_KEY)
    val device = NSLocale.preferredLanguages.firstOrNull() as? String ?: "en"
    if (override != null) defaults.setObject(override, LANGUAGES_KEY)
    device
}

private val LocalLocale = staticCompositionLocalOf { deviceLocale }

internal actual val deviceLanguage: String
    get() = deviceLocale

@Composable
public actual fun appLocale(): String = LocalLocale.current

@Composable
internal actual fun provideAppLocale(value: String?): ProvidedValue<*> {
    val locale = remember(value) {
        val defaults = NSUserDefaults.standardUserDefaults
        if (value == null) defaults.removeObjectForKey(LANGUAGES_KEY) else defaults.setObject(listOf(value), LANGUAGES_KEY)
        value ?: deviceLocale
    }
    return LocalLocale.provides(locale)
}

@Composable
public actual fun rememberScriptFamily(path: String?, readBytes: suspend (path: String) -> ByteArray): FontFamily? = null

public actual val deviceRegion: String?
    get() = (NSLocale.currentLocale.objectForKey(NSLocaleCountryCode) as? String)?.ifEmpty { null }
