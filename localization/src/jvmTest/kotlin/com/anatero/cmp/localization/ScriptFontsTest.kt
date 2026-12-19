package com.anatero.cmp.localization

import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScriptFontsTest {
    private fun bytes(name: String) = File("src/wasmJsMain/composeResources/font/$name").readBytes()

    private fun family(name: String): FontFamily {
        val bytes = bytes(name)
        return scriptFamily(bytes) { weight, variation -> Font(name, bytes, weight, variationSettings = variation) }
    }

    private val measurer = TextMeasurer(createFontFamilyResolver(), Density(1f), LayoutDirection.Rtl)

    private fun ink(family: FontFamily, weight: FontWeight, text: String): Long {
        val layout = measurer.measure(text, TextStyle(fontFamily = family, fontWeight = weight, fontSize = 48.sp))
        val bitmap = ImageBitmap(layout.size.width, layout.size.height)
        layout.multiParagraph.paint(Canvas(bitmap), Color.Black)
        val pixels = bitmap.toPixelMap()
        var sum = 0L
        for (x in 0 until pixels.width) for (y in 0 until pixels.height) sum += (pixels[x, y].alpha * 255).toLong()
        return sum
    }

    @Test
    fun variableFontsHaveAWeightAxis() {
        for (name in listOf("noto_sans_hebrew.ttf", "noto_sans_arabic.ttf", "noto_sans_devanagari.ttf")) {
            assertEquals(100..900, bytes(name).weightAxis(), name)
        }
    }

    @Test
    fun staticFontsHaveNone() {
        for (name in listOf("noto_sans_sc.otf", "noto_sans_jp.otf")) assertNull(bytes(name).weightAxis(), name)
    }

    @Test
    fun hebrewIsNotThinAtNormalWeight() {
        val bytes = bytes("noto_sans_hebrew.ttf")
        val fontDefault = FontFamily(Font("thin", bytes))
        val text = "שלום עולם"
        assertTrue(ink(family("noto_sans_hebrew.ttf"), FontWeight.Normal, text) > ink(fontDefault, FontWeight.Normal, text) * 3 / 2)
    }

    @Test
    fun eachWeightIsHeavierThanTheLast() {
        for ((name, text) in listOf(
            "noto_sans_hebrew.ttf" to "שלום עולם",
            "noto_sans_arabic.ttf" to "مرحبا بالعالم",
            "noto_sans_devanagari.ttf" to "नमस्ते दुनिया",
        )) {
            val family = family(name)
            val inks = scriptWeights.map { ink(family, it, text) }
            assertEquals(inks.sorted().distinct(), inks, "$name: $inks")
        }
    }
}
