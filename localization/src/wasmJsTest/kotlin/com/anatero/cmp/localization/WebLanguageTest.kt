@file:OptIn(ExperimentalWasmJsInterop::class)

package com.anatero.cmp.localization

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import androidx.compose.ui.text.intl.Locale as ComposeLocale

private fun installTheReadmeHook(): Unit = js(
    """{
        if (window.__hooked) return;
        window.__hooked = true;
        window.__languageChanges = 0;
        window.addEventListener('languagechange', function () { window.__languageChanges++; });
        var languages = Object.getOwnPropertyDescriptor(Navigator.prototype, "languages");
        Object.defineProperty(Navigator.prototype, "languages", Object.assign({}, languages, {
            get: function () { return window.__customLocale ? [window.__customLocale] : languages.get.apply(this); }
        }));
    }""",
)

private fun languageChanges(): Int = js("window.__languageChanges")

private fun browserLanguage(): String = js("window.navigator.language")

private fun forgetTheLanguage(): Unit = js(
    "{ window.__customLocale = undefined; window.dispatchEvent(new Event('languagechange')); }",
)

@OptIn(ExperimentalTestApi::class)
class WebLanguageTest {
    @BeforeTest
    fun startFromTheBrowsersLanguage() {
        installTheReadmeHook()
        forgetTheLanguage()
    }

    @Test
    fun theLocaleComposeResourcesReadSwitchesWithTheLanguage() = runComposeUiTest {
        var language by mutableStateOf(french)
        var read = ""
        var app = ""
        setContent {
            ProvideLanguage(language) {
                read = ComposeLocale.current.language
                app = appLocale()
            }
        }
        waitForIdle()
        assertEquals("fr" to "fr", read to app)

        language = hebrew
        waitForIdle()
        assertEquals("he" to "he", read to app)

        language = english
        waitForIdle()
        assertEquals("en" to "en", read to app)
    }

    @Test
    fun thePageHearsOneChangeForEachNewLanguageAndNoneOtherwise() = runComposeUiTest {
        var language by mutableStateOf(french)
        var tick by mutableStateOf(0)
        var shown by mutableStateOf(true)
        val before = languageChanges()
        setContent {
            tick
            if (shown) ProvideLanguage(language) { tick }
        }
        waitForIdle()
        assertEquals(1, languageChanges() - before)

        tick++
        waitForIdle()
        shown = false
        waitForIdle()
        shown = true
        waitForIdle()
        assertEquals(1, languageChanges() - before, "the same language is not announced again")

        language = hebrew
        waitForIdle()
        assertEquals(2, languageChanges() - before)
    }

    @Test
    fun theDevicesLanguageStaysItsOwn() = runComposeUiTest {
        val device = browserLanguage()
        setContent { ProvideLanguage(if (device.startsWith("he")) french else hebrew) {} }
        waitForIdle()
        assertEquals(device, deviceLanguage)
    }
}
