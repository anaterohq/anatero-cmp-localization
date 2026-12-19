package com.anatero.cmp.localization

import com.anatero.cmp.localization.resources.Res
import com.anatero.cmp.localization.resources.flag_br
import com.anatero.cmp.localization.resources.flag_gb
import com.anatero.cmp.localization.resources.flag_il
import com.anatero.cmp.localization.resources.flag_pt
import com.anatero.cmp.localization.resources.flag_us
import kotlin.test.Test
import kotlin.test.assertEquals

class AppLanguageTest {
    @Test
    fun savedChoiceWinsOverDevice() {
        assertEquals(AppLanguage.FR, AppLanguage.resolve(saved = "fr", device = "de"))
    }

    @Test
    fun deviceLanguageWhenNothingSaved() {
        assertEquals(AppLanguage.JA, AppLanguage.resolve(saved = null, device = "ja"))
    }

    @Test
    fun unknownSavedFallsBackToDevice() {
        assertEquals(AppLanguage.DE, AppLanguage.resolve(saved = "xx", device = "de"))
    }

    @Test
    fun englishWhenNeitherIsKnown() {
        assertEquals(AppLanguage.EN, AppLanguage.resolve(saved = "xx", device = "ko"))
    }

    @Test
    fun oldJavaHebrewCodeMeansHebrew() {
        assertEquals(AppLanguage.HE, AppLanguage.resolve(saved = "iw", device = "en"))
        assertEquals(AppLanguage.HE, AppLanguage.resolve(saved = null, device = "iw"))
    }

    @Test
    fun aWholeTagCountsByItsLanguage() {
        assertEquals(AppLanguage.PT, AppLanguage.resolve(saved = null, device = "pt-BR"))
        assertEquals(AppLanguage.EN, AppLanguage.resolve(saved = null, device = "en_US"))
        assertEquals(AppLanguage.ZH, AppLanguage.resolve(saved = null, device = "zh-Hans"))
        assertEquals(AppLanguage.ZH, AppLanguage.resolve(saved = null, device = "zh-Hant-TW"))
        assertEquals(AppLanguage.ES, AppLanguage.resolve(saved = "es-419", device = "fr"))
        assertEquals(AppLanguage.HE, AppLanguage.resolve(saved = null, device = "iw_IL"))
    }

    @Test
    fun codesMatchInAnyCase() {
        assertEquals(AppLanguage.FR, AppLanguage.resolve(saved = "FR", device = "en"))
        assertEquals(AppLanguage.DE, AppLanguage.resolve(saved = null, device = "DE-de"))
    }

    @Test
    fun emptyOrPartialCodesFallThrough() {
        assertEquals(AppLanguage.JA, AppLanguage.resolve(saved = "", device = "ja-JP"))
        assertEquals(AppLanguage.EN, AppLanguage.resolve(saved = "-PT", device = ""))
        assertEquals(AppLanguage.EN, AppLanguage.resolve(saved = "ptx", device = "english"))
    }

    @Test
    fun onlyArabicAndHebrewAreRightToLeft() {
        assertEquals(setOf(AppLanguage.AR, AppLanguage.HE), AppLanguage.entries.filter { it.rtl }.toSet())
    }

    @Test
    fun codesAreUnique() {
        assertEquals(AppLanguage.entries.size, AppLanguage.entries.map { it.code }.toSet().size)
    }

    @Test
    fun dutchIsALanguage() {
        assertEquals(AppLanguage.NL, AppLanguage.resolve(saved = null, device = "nl"))
    }

    @Test
    fun britishEnglishShowsTheUnionFlag() {
        assertEquals(Res.drawable.flag_gb, AppLanguage.EN.flagIn("GB"))
        assertEquals(Res.drawable.flag_gb, AppLanguage.EN.flagIn("gb"))
        assertEquals(Res.drawable.flag_us, AppLanguage.EN.flagIn("US"))
        assertEquals(Res.drawable.flag_us, AppLanguage.EN.flagIn(null))
    }

    @Test
    fun portugalShowsItsOwnFlag() {
        assertEquals(Res.drawable.flag_pt, AppLanguage.PT.flagIn("PT"))
        assertEquals(Res.drawable.flag_br, AppLanguage.PT.flagIn("BR"))
    }

    @Test
    fun aRegionOnlyChangesItsOwnLanguagesFlag() {
        assertEquals(AppLanguage.FR.flag, AppLanguage.FR.flagIn("GB"))
        assertEquals(AppLanguage.NL.flag, AppLanguage.NL.flagIn("PT"))
    }

    @Test
    fun anAppsOwnLanguageResolvesFromItsList() {
        val italian = AppLanguage("it", "Italiano", Res.drawable.flag_us)
        val languages = AppLanguage.entries + italian
        assertEquals(italian, AppLanguage.resolve(saved = "it", device = "en", languages = languages))
        assertEquals(italian, AppLanguage.resolve(saved = null, device = "it-IT", languages = languages))
        assertEquals(AppLanguage.EN, AppLanguage.resolve(saved = "it", device = "ko"))
    }

    @Test
    fun onlyTheAppsLanguagesResolve() {
        val languages = listOf(AppLanguage.EN, AppLanguage.FR)
        assertEquals(AppLanguage.EN, AppLanguage.resolve(saved = null, device = "de", languages = languages))
        assertEquals(AppLanguage.FR, AppLanguage.resolve(saved = "de", device = "ko", languages = languages, fallback = AppLanguage.FR))
    }

    @Test
    fun anAppsOwnLanguageKeepsItsFlagEverywhere() {
        val british = AppLanguage("en", "English", Res.drawable.flag_br)
        assertEquals(Res.drawable.flag_br, british.flagIn("GB"))
    }

    @Test
    fun languagesWithTheSamePropertiesAreEqual() {
        assertEquals(AppLanguage.HE, AppLanguage("he", "עברית", Res.drawable.flag_il, rtl = true))
        assertEquals(AppLanguage.HE.hashCode(), AppLanguage("he", "עברית", Res.drawable.flag_il, rtl = true).hashCode())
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
