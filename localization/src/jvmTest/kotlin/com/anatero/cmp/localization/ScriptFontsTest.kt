package com.anatero.cmp.localization

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ScriptFontsTest {
    private fun ByteArray.put16(at: Int, value: Int) {
        this[at] = (value shr 8).toByte()
        this[at + 1] = value.toByte()
    }

    private fun ByteArray.put32(at: Int, value: Int) {
        put16(at, value ushr 16)
        put16(at + 2, value and 0xFFFF)
    }

    private fun ByteArray.putTag(at: Int, tag: String) = tag.forEachIndexed { i, c -> this[at + i] = c.code.toByte() }

    private fun font(vararg axes: Triple<String, Int, Int>): ByteArray {
        val fvar = 12 + 16
        val axesOffset = 16
        val bytes = ByteArray(fvar + axesOffset + 20 * axes.size)
        bytes.put16(4, 1)
        bytes.putTag(12, "fvar")
        bytes.put32(12 + 8, fvar)
        bytes.put16(fvar + 4, axesOffset)
        bytes.put16(fvar + 8, axes.size)
        bytes.put16(fvar + 10, 20)
        axes.forEachIndexed { i, (tag, min, max) ->
            val axis = fvar + axesOffset + 20 * i
            bytes.putTag(axis, tag)
            bytes.put32(axis + 4, min shl 16)
            bytes.put32(axis + 12, max shl 16)
        }
        return bytes
    }

    private fun weightsOf(bytes: ByteArray): List<Pair<FontWeight, FontVariation.Settings>> {
        val made = mutableListOf<Pair<FontWeight, FontVariation.Settings>>()
        val family: FontFamily = scriptFamily(bytes) { weight, variation ->
            made += weight to variation
            Font("test", bytes, weight, variationSettings = variation)
        }
        assertEquals(made.map { it.first }, (family as FontListFontFamily).fonts.map { it.weight })
        return made
    }

    @Test
    fun aVariableFontHasAWeightAxis() {
        assertEquals(100..900, font(Triple("wdth", 75, 125), Triple("wght", 100, 900)).weightAxis())
    }

    @Test
    fun aStaticFontHasNone() {
        assertNull(font().weightAxis())
        assertNull(font(Triple("wdth", 75, 125)).weightAxis())
        assertNull(ByteArray(3).weightAxis())
    }

    @Test
    fun aVariableFontGetsEachWeightFromItsAxis() {
        val made = weightsOf(font(Triple("wght", 100, 900)))
        assertEquals(scriptWeights, made.map { it.first })
        assertEquals(
            scriptWeights.map { FontVariation.Settings(FontVariation.weight(it.weight)) },
            made.map { it.second },
        )
    }

    @Test
    fun weightsOutsideTheAxisAreClamped() {
        val made = weightsOf(font(Triple("wght", 450, 650)))
        assertEquals(listOf(450, 500, 600, 650).map { FontVariation.Settings(FontVariation.weight(it)) }, made.map { it.second })
    }

    @Test
    fun aStaticFontIsOneNormalFont() {
        assertEquals(listOf(FontWeight.Normal), weightsOf(font()).map { it.first })
    }
}
