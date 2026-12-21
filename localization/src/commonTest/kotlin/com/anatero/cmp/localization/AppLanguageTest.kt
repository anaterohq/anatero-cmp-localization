package com.anatero.cmp.localization

import kotlin.test.Test
import kotlin.test.assertEquals

internal val english = AppLanguage("en", "English")
internal val spanish = AppLanguage("es", "Español")
internal val french = AppLanguage("fr", "Français")
internal val german = AppLanguage("de", "Deutsch")
internal val portuguese = AppLanguage("pt", "Português")
internal val chinese = AppLanguage("zh", "中文")
internal val japanese = AppLanguage("ja", "日本語")
internal val arabic = AppLanguage("ar", "العربية", rtl = true)
internal val hebrew = AppLanguage("he", "עברית", rtl = true)
internal val languages = listOf(english, spanish, french, german, portuguese, chinese, japanese, arabic, hebrew)

class AppLanguageTest {
    private fun resolve(saved: String?, device: String) = AppLanguage.resolve(saved, device, languages, english)

    @Test
    fun savedChoiceWinsOverDevice() {
        assertEquals(french, resolve(saved = "fr", device = "de"))
    }

    @Test
    fun deviceLanguageWhenNothingSaved() {
        assertEquals(japanese, resolve(saved = null, device = "ja"))
    }

    @Test
    fun unknownSavedFallsBackToDevice() {
        assertEquals(german, resolve(saved = "xx", device = "de"))
    }

    @Test
    fun theFallbackWhenNeitherIsKnown() {
        assertEquals(english, resolve(saved = "xx", device = "ko"))
        assertEquals(french, AppLanguage.resolve(saved = "xx", device = "ko", languages = languages, fallback = french))
    }

    @Test
    fun oldJavaHebrewCodeMeansHebrew() {
        assertEquals(hebrew, resolve(saved = "iw", device = "en"))
        assertEquals(hebrew, resolve(saved = null, device = "iw"))
    }

    @Test
    fun aWholeTagCountsByItsLanguage() {
        assertEquals(portuguese, resolve(saved = null, device = "pt-BR"))
        assertEquals(english, resolve(saved = null, device = "en_US"))
        assertEquals(chinese, resolve(saved = null, device = "zh-Hans"))
        assertEquals(chinese, resolve(saved = null, device = "zh-Hant-TW"))
        assertEquals(spanish, resolve(saved = "es-419", device = "fr"))
        assertEquals(hebrew, resolve(saved = null, device = "iw_IL"))
    }

    @Test
    fun codesMatchInAnyCase() {
        assertEquals(french, resolve(saved = "FR", device = "en"))
        assertEquals(german, resolve(saved = null, device = "DE-de"))
        val upper = AppLanguage("DE", "Deutsch")
        assertEquals(upper, AppLanguage.resolve(saved = "de", device = "en", languages = listOf(upper), fallback = english))
    }

    @Test
    fun emptyOrPartialCodesFallThrough() {
        assertEquals(japanese, resolve(saved = "", device = "ja-JP"))
        assertEquals(english, resolve(saved = "-PT", device = ""))
        assertEquals(english, resolve(saved = "ptx", device = "english"))
    }

    @Test
    fun onlyTheAppsLanguagesResolve() {
        val two = listOf(english, french)
        assertEquals(english, AppLanguage.resolve(saved = null, device = "de", languages = two, fallback = english))
        assertEquals(french, AppLanguage.resolve(saved = "de", device = "ko", languages = two, fallback = french))
    }

    @Test
    fun languagesWithTheSamePropertiesAreEqual() {
        assertEquals(hebrew, AppLanguage("he", "עברית", rtl = true))
        assertEquals(hebrew.hashCode(), AppLanguage("he", "עברית", rtl = true).hashCode())
        assertEquals(false, hebrew == AppLanguage("he", "עברית"))
    }

    @Test
    fun regionComesFromTheTag() {
        assertEquals("GB", regionOf("en-GB"))
        assertEquals("CN", regionOf("zh-Hans-CN"))
        assertEquals("419", regionOf("es-419"))
        assertEquals("PT", regionOf("pt_pt"))
        assertEquals(null, regionOf("en"))
    }
}
