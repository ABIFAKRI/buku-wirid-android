package com.nurulhayah.wirid.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sentuhan dengan pegas: mengecil sedikit saat ditekan, tanpa riak. */
fun Modifier.pressable(scaleTo: Float = 0.955f, enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (pressed) scaleTo else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 520f),
    )
    this
        .graphicsLayer { scaleX = s; scaleY = s }
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
}

/** Menelan sentuhan supaya tidak tembus ke lapisan di bawahnya. */
fun Modifier.swallowClicks(): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    this.clickable(interactionSource = src, indication = null, onClick = {})
}

/** Tombol bundar kaca 44 dp. */
@Composable
fun RoundButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable BoxScope.() -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier
            .size(44.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.4f }
            .pressable(scaleTo = 0.9f, enabled = enabled, onClick = onClick)
            .clip(CircleShape)
            .background(p.glass)
            .border(1.dp, p.line, CircleShape),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** Tombol pil. primary: latar tinta, selain itu kaca. */
@Composable
fun PillButton(text: String, primary: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .defaultMinSize(minHeight = 46.dp)
            .pressable(scaleTo = 0.95f, onClick = onClick)
            .clip(shape)
            .background(if (primary) p.ink else p.glass)
            .border(1.dp, if (primary) Color.Transparent else p.line, shape)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        T(text, 14.sp, if (primary) p.bg else p.ink, weight = FontWeight.Bold)
    }
}

/** Latar: gradasi lembut dengan tiga cahaya. phase() dibaca di lapisan gambar saja, jadi tidak memicu susun ulang. */
@Composable
fun SkyBlob(color: Color, fx: Float, fy: Float, dx: Float, dy: Float, phase: State<Float>?) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val k = phase?.value ?: 0f
                translationX = size.width * dx * k
                translationY = size.height * dy * k
                val s = 1f + 0.12f * k
                scaleX = s
                scaleY = s
            }
            .drawWithCache {
                val r = size.maxDimension * 0.46f
                val c = Offset(size.width * fx, size.height * fy)
                val brush = Brush.radialGradient(listOf(color.copy(alpha = 0.8f), color.copy(alpha = 0f)), center = c, radius = r)
                onDrawBehind { drawCircle(brush, r, c) }
            }
    )
}
