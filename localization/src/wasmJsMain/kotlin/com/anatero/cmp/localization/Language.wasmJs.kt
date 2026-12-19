package com.anatero.cmp.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.platform.Font
import com.anatero.cmp.localization.resources.Res
import kotlin.coroutines.cancellation.CancellationException

@JsName("window")
private external object Window {
    var __customLocale: String?
}

private val LocalLocale = staticCompositionLocalOf { Locale.current }

@Composable
public actual fun appLocale(): String = LocalLocale.current.toString()

@Composable
internal actual fun provideAppLocale(value: String?): ProvidedValue<*> {
    val locale = remember(value) {
        Window.__customLocale = value?.replace('_', '-')
        Locale.current
    }
    return LocalLocale.provides(locale)
}

private fun fontPath(language: AppLanguage) = when (language) {
    AppLanguage.HE -> "font/noto_sans_hebrew.ttf"
    AppLanguage.AR -> "font/noto_sans_arabic.ttf"
    AppLanguage.HI -> "font/noto_sans_devanagari.ttf"
    AppLanguage.ZH -> "font/noto_sans_sc.otf"
    AppLanguage.JA -> "font/noto_sans_jp.otf"
    else -> null
}

private val families = mutableStateMapOf<String, FontFamily>()

@OptIn(ExperimentalWasmJsInterop::class)
private fun consoleWarn(message: String): Unit = js("console.warn(message)")

@Composable
public actual fun rememberScriptFamily(language: AppLanguage): FontFamily? {
    val path = fontPath(language) ?: return null
    LaunchedEffect(path) {
        if (path !in families) {
            try {
                val bytes = Res.readBytes(path)
                families[path] = scriptFamily(bytes) { weight, variation ->
                    Font(path, bytes, weight, variationSettings = variation)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                consoleWarn("anatero-cmp-localization: could not load $path, so its script keeps the default font: $e")
            }
        }
    }
    return families[path]
}

@JsName("navigator")
private external object Navigator {
    val language: String
}

internal actual val deviceLanguage: String
    get() = Navigator.language

/** From `navigator.language`, which the `index.html` hook leaves alone: it only replaces `navigator.languages`. */
public actual val deviceRegion: String?
    get() = regionOf(Navigator.language)
