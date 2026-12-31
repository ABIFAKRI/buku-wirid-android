package com.nurulhayah.wirid.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser

private fun parse(d: String): Path = PathParser().parsePathString(d).toPath()

/** Ikon bacaan (kanvas 48 x 48): garis berwarna kelompok, isi lembut, dan aksen emas. */
@Composable
fun WiridIcon(name: String, tint: Color, gold: Color, modifier: Modifier = Modifier) {
    val layers = remember(name) {
        (WiridIconData.map[name] ?: emptyList()).map { it.kind to parse(it.d) }
    }
    Canvas(modifier) {
        val s = size.minDimension / 48f
        val stroke = Stroke(width = 2.3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        scale(s, s, pivot = Offset.Zero) {
            for ((kind, path) in layers) {
                when (kind) {
                    1 -> drawPath(path, tint.copy(alpha = 0.2f))
                    2 -> {
                        drawPath(path, tint.copy(alpha = 0.25f))
                        drawPath(path, tint, style = stroke)
                    }
                    3 -> drawPath(path, gold)
                    else -> drawPath(path, tint, style = stroke)
                }
            }
        }
    }
}

/** Ikon garis kecil untuk tombol (kanvas 24 x 24). */
@Composable
fun LineIcon(d: String, color: Color, modifier: Modifier = Modifier, fill: Boolean = false, width: Float = 2f) {
    val path = remember(d) { parse(d) }
    Canvas(modifier) {
        val s = size.minDimension / 24f
        scale(s, s, pivot = Offset.Zero) {
            if (fill) drawPath(path, color)
            else drawPath(path, color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

object Ic {
    const val HOME = "M4 11l8-7 8 7v8a1 1 0 0 1-1 1h-4v-6h-6v6H5a1 1 0 0 1-1-1z"
    const val TASBIH = "M4 12a8 8 0 1 0 16 0a8 8 0 1 0-16 0zM9.5 12a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0-5 0z"
    const val QIBLA = "M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0-17 0zM15.5 8.5l-2 5-5 2 2-5z"
    const val ABOUT = "M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0-17 0zM12 11v5.5M12 7.5v.5"
    const val WEB = "M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0-17 0zM3.5 12h17M12 3.5c2.6 2.4 3.9 5.2 3.9 8.5s-1.3 6.1-3.9 8.5c-2.6-2.4-3.9-5.2-3.9-8.5s1.3-6.1 3.9-8.5z"
    const val BACK = "M14.5 5l-7 7 7 7"
    const val MOON = "M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z"
    const val SUN = "M8 12a4 4 0 1 0 8 0a4 4 0 1 0-8 0zM12 3v2M12 19v2M3 12h2M19 12h2M5.6 5.6l1.4 1.4M17 17l1.4 1.4M18.4 5.6L17 7M7 17l-1.4 1.4"
    const val LINGKARAN = "M4 12a8 8 0 1 0 16 0a8 8 0 1 0-16 0z"
    const val SEPARUH = "M12 4a8 8 0 0 1 0 16z"
    const val CENTANG = "M5 12.5l4.5 4.5L19 7.5"
    const val SEARCH = "M4.5 11a6.5 6.5 0 1 0 13 0a6.5 6.5 0 1 0-13 0zM16 16l4.5 4.5"
    const val PLAY = "M8 5.5v13l11-6.5z"
}
