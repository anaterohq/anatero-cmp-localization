package com.anatero.cmp.localization

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

internal val scriptWeights = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)

internal fun scriptFamily(
    bytes: ByteArray,
    font: (weight: FontWeight, variation: FontVariation.Settings) -> Font,
): FontFamily {
    val axis = bytes.weightAxis() ?: return FontFamily(font(FontWeight.Normal, FontVariation.Settings()))
    return FontFamily(
        scriptWeights.map { weight ->
            font(weight, FontVariation.Settings(FontVariation.weight(weight.weight.coerceIn(axis))))
        },
    )
}

internal fun ByteArray.weightAxis(): IntRange? {
    val tables = u16(4) ?: return null
    val fvar = (0 until tables).firstNotNullOfOrNull { i ->
        val record = 12 + 16 * i
        if (tag(record) == "fvar") u32(record + 8) else null
    } ?: return null
    val axesOffset = u16(fvar + 4) ?: return null
    val axisCount = u16(fvar + 8) ?: return null
    val axisSize = u16(fvar + 10) ?: return null
    return (0 until axisCount).firstNotNullOfOrNull { i ->
        val axis = fvar + axesOffset + axisSize * i
        if (tag(axis) != "wght") return@firstNotNullOfOrNull null
        val min = u32(axis + 4) ?: return@firstNotNullOfOrNull null
        val max = u32(axis + 12) ?: return@firstNotNullOfOrNull null
        (min shr 16)..(max shr 16)
    }
}

private fun ByteArray.u16(at: Int): Int? =
    if (at < 0 || at + 2 > size) null else (this[at].toInt() and 0xFF shl 8) or (this[at + 1].toInt() and 0xFF)

private fun ByteArray.u32(at: Int): Int? {
    val high = u16(at) ?: return null
    val low = u16(at + 2) ?: return null
    return (high shl 16) or low
}

private fun ByteArray.tag(at: Int): String? =
    if (at < 0 || at + 4 > size) null else (at until at + 4).map { this[it].toInt().toChar() }.joinToString("")
