package com.anatero.cmp.localization

import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import java.util.Locale

@Composable
public actual fun appLocale(): String = LocalConfiguration.current.locales[0].toString()

@Composable
internal actual fun provideAppLocale(value: String?): ProvidedValue<*> {
    val configuration = LocalConfiguration.current
    val resources = LocalContext.current.resources
    val localized = remember(value, configuration, resources) {
        val locale = if (value == null) Resources.getSystem().configuration.locales[0] else Locale.forLanguageTag(value)
        Locale.setDefault(locale)
        Configuration(configuration).apply { setLocale(locale) }.also {
            @Suppress("DEPRECATION")
            resources.updateConfiguration(it, resources.displayMetrics)
        }
    }
    return LocalConfiguration.provides(localized)
}

@Composable
public actual fun rememberScriptFamily(path: String?, readBytes: suspend (path: String) -> ByteArray): FontFamily? = null

internal actual val deviceLanguage: String
    get() = Resources.getSystem().configuration.locales[0].toLanguageTag()

public actual val deviceRegion: String?
    get() = Resources.getSystem().configuration.locales[0].country.ifEmpty { null }
