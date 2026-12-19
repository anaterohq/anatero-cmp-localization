package com.anatero.cmp.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import com.anatero.cmp.localization.resources.Res
import com.anatero.cmp.localization.resources.greeting
import org.jetbrains.compose.resources.stringResource
import java.util.Locale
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
    fun stringsSwitchWithTheLanguage() = runComposeUiTest {
        var language by mutableStateOf(AppLanguage.EN)
        var text = ""
        setContent { ProvideLanguage(language) { text = stringResource(Res.string.greeting) } }
        waitForIdle()
        assertEquals("Hello", text)

        language = AppLanguage.FR
        waitForIdle()
        assertEquals("Bonjour", text)

        language = AppLanguage.HE
        waitForIdle()
        assertEquals("שלום", text)

        language = AppLanguage.DE
        waitForIdle()
        assertEquals("Hello", text, "a language without its own strings falls back to the default ones")
    }

    @Test
    fun appLocaleFollowsTheLanguage() = runComposeUiTest {
        var language by mutableStateOf(AppLanguage.JA)
        var locale = ""
        setContent { ProvideLanguage(language) { locale = appLocale() } }
        waitForIdle()
        assertEquals("ja", locale)

        language = AppLanguage.PT
        waitForIdle()
        assertEquals("pt", locale)
    }

    @Test
    fun arabicAndHebrewLayOutRightToLeftAndTheRestLeftToRight() = runComposeUiTest {
        var language by mutableStateOf(AppLanguage.EN)
        var direction: LayoutDirection? = null
        setContent { ProvideLanguage(language) { direction = LocalLayoutDirection.current } }
        for (each in AppLanguage.entries) {
            language = each
            waitForIdle()
            assertEquals(if (each == AppLanguage.AR || each == AppLanguage.HE) LayoutDirection.Rtl else LayoutDirection.Ltr, direction, each.code)
        }
    }

    @Test
    fun recomposingWithTheSameLanguageDoesNotApplyItAgain() = runComposeUiTest {
        var language by mutableStateOf(AppLanguage.FR)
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

        language = AppLanguage.DE
        waitForIdle()
        assertEquals("de", Locale.getDefault().language, "a new language is applied")
    }
}
