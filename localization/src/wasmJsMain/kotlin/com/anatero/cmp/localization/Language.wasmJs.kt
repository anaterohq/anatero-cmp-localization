package com.anatero.cmp.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.platform.Font
import kotlin.coroutines.cancellation.CancellationException

@JsName("window")
private external object Window {
    var __customLocale: String?
}

/** Compose reads `navigator.languages` when it starts, and again only on this event. */
@OptIn(ExperimentalWasmJsInterop::class)
private fun announceLanguageChange(): Unit = js("{ window.dispatchEvent(new Event('languagechange')); }")

private val LocalLocale = staticCompositionLocalOf { Locale.current }

@Composable
public actual fun appLocale(): String = LocalLocale.current.toString()

@Composable
internal actual fun provideAppLocale(value: String?): ProvidedValue<*> {
    val locale = remember(value) {
        val custom = value?.replace('_', '-')
        if (Window.__customLocale != custom) {
            Window.__customLocale = custom
            announceLanguageChange()
        }
        Locale.current
    }
    return LocalLocale.provides(locale)
}

private val families = mutableStateMapOf<String, FontFamily>()

@OptIn(ExperimentalWasmJsInterop::class)
private fun consoleWarn(message: String): Unit = js("console.warn(message)")

@Composable
public actual fun rememberScriptFamily(path: String?, readBytes: suspend (path: String) -> ByteArray): FontFamily? {
    val read by rememberUpdatedState(readBytes)
    LaunchedEffect(path) {
        if (path != null && path !in families) {
            try {
                val bytes = read(path)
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
    return path?.let { families[it] }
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
