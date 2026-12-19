package com.anatero.cmp.localization

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class NativeNameFontsTest {
    @Test
    fun everyNonLatinNameHasItsFontAndLatinNamesHaveNone() = runComposeUiTest {
        var fonts: Map<AppLanguage, FontFamily> = emptyMap()
        setContent { fonts = rememberNativeNameFonts() }
        waitForIdle()
        assertEquals(setOf(AppLanguage.ZH, AppLanguage.JA, AppLanguage.HI, AppLanguage.AR, AppLanguage.HE), fonts.keys)
        assertEquals(fonts[AppLanguage.ZH], fonts[AppLanguage.JA], "Chinese and Japanese share one CJK font")
    }
}
