package com.anatero.cmp.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ProvideLanguageTest {
    private lateinit var saved: Locale

    @BeforeTest
    fun saveDefaultLocale() {
        saved = Locale.getDefault()
        Locale.setDefault(Locale.ENGLISH)
    }

    @AfterTest
    fun restoreDefaultLocale() {
        Locale.setDefault(saved)
    }

    @Test
    fun theLocaleComposeResourcesReadSwitchesWithTheLanguage() = runComposeUiTest {
        var language by mutableStateOf(english)
        var read = ""
        setContent { ProvideLanguage(language) { read = ComposeLocale.current.language } }
        waitForIdle()
        assertEquals("en", read)

        language = french
        waitForIdle()
        assertEquals("fr", read)

        language = hebrew
        waitForIdle()
        assertEquals("he", read)
    }

    @Test
    fun appLocaleFollowsTheLanguage() = runComposeUiTest {
        var language by mutableStateOf(japanese)
        var locale = ""
        setContent { ProvideLanguage(language) { locale = appLocale() } }
        waitForIdle()
        assertEquals("ja", locale)

        language = portuguese
        waitForIdle()
        assertEquals("pt", locale)
    }

    @Test
    fun arabicAndHebrewLayOutRightToLeftAndTheRestLeftToRight() = runComposeUiTest {
        var language by mutableStateOf(english)
        var direction: LayoutDirection? = null
        setContent { ProvideLanguage(language) { direction = LocalLayoutDirection.current } }
        for (each in languages) {
            language = each
            waitForIdle()
            assertEquals(if (each == arabic || each == hebrew) LayoutDirection.Rtl else LayoutDirection.Ltr, direction, each.code)
        }
    }

    @Test
    fun recomposingWithTheSameLanguageDoesNotApplyItAgain() = runComposeUiTest {
        var language by mutableStateOf(french)
        var tick by mutableStateOf(0)
        var contentSaw = -1
        val contents: List<@Composable () -> Unit> = listOf({ contentSaw = 0 }, { contentSaw = 1 })
        setContent { ProvideLanguage(language, contents[tick]) }
        waitForIdle()
        assertEquals("fr", Locale.getDefault().language)

        Locale.setDefault(Locale.KOREAN)
        tick++
        waitForIdle()
        assertEquals(1, contentSaw, "the provider recomposed with new content")
        assertEquals(Locale.KOREAN, Locale.getDefault(), "the same language is not applied again")

        language = german
        waitForIdle()
        assertEquals("de", Locale.getDefault().language, "a new language is applied")
    }
}
