package com.anatero.cmp.localization

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

class DeviceLocaleTest {
    @Test
    fun languageAndCountryMakeTheLocale() {
        assertEquals(Locale.forLanguageTag("en-GB"), deviceLocale("en", "GB"))
        assertEquals("pt_BR", deviceLocale("pt", "BR").toString())
    }

    @Test
    fun aMissingCountryLeavesTheLanguageAlone() {
        assertEquals(Locale.forLanguageTag("fr"), deviceLocale("fr", ""))
        assertEquals(Locale.forLanguageTag("fr"), deviceLocale("fr", null))
    }

    @Test
    fun oldJavaHebrewCodeStillMakesHebrew() {
        assertEquals(Locale.forLanguageTag("he-IL"), deviceLocale("iw", "IL"))
    }

    @Test
    fun noLanguageAtAllIsTheRootLocale() {
        assertEquals(Locale.ROOT, deviceLocale(null, null))
        assertEquals(Locale.ROOT, deviceLocale("", ""))
    }

    @Test
    fun resolveReadsTheDeviceNotTheLanguagePickedInTheApp() {
        val saved = Locale.getDefault()
        val system = System.getProperty("user.language")
        try {
            Locale.setDefault(if (system == "ja") Locale.KOREAN else Locale.JAPANESE)
            assertEquals(AppLanguage.resolve(null, system, languages, english), AppLanguage.resolve(null, languages = languages, fallback = english))
        } finally {
            Locale.setDefault(saved)
        }
    }

    @Test
    fun readsTheSystemProperties() {
        assertEquals(
            deviceLocale(System.getProperty("user.language"), System.getProperty("user.country")),
            deviceLocale(),
        )
    }
}
