package com.anatero.cmp.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.anatero.cmp.localization.resources.Res
import com.anatero.cmp.localization.resources.language_names_arabic
import com.anatero.cmp.localization.resources.language_names_cjk
import com.anatero.cmp.localization.resources.language_names_devanagari
import com.anatero.cmp.localization.resources.language_names_hebrew
import org.jetbrains.compose.resources.Font

/**
 * The fonts that draw each non-Latin [AppLanguage.nativeName] in its own script: 中文, 日本語, हिन्दी, العربية and עברית.
 * Give one to the language menu's item text (`Text(language.nativeName, fontFamily = fonts[language])`). Latin names
 * have no entry and use the theme's font.
 *
 * On web, Compose has no font for those scripts until [rememberScriptFamily] downloads one, so a menu listing every
 * language would show boxes. These fonts hold only the glyphs of the names, a few KB each, frozen at SemiBold like
 * Material's `labelLarge`. Read it where the menu's button is, so the names are ready before the menu first opens.
 * Languages an app adds itself have no entry either.
 */
@Composable
public fun rememberNativeNameFonts(): Map<AppLanguage, FontFamily> {
    val cjk = FontFamily(Font(Res.font.language_names_cjk))
    val devanagari = FontFamily(Font(Res.font.language_names_devanagari, FontWeight.SemiBold))
    val arabic = FontFamily(Font(Res.font.language_names_arabic, FontWeight.SemiBold))
    val hebrew = FontFamily(Font(Res.font.language_names_hebrew, FontWeight.SemiBold))
    return remember(cjk, devanagari, arabic, hebrew) {
        mapOf(
            AppLanguage.ZH to cjk, AppLanguage.JA to cjk, AppLanguage.HI to devanagari,
            AppLanguage.AR to arabic, AppLanguage.HE to hebrew,
        )
    }
}
