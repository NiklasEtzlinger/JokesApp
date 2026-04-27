package com.example.jokesapp

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class CardDensity { Compact, Regular, Comfy }

@Composable
fun JokeCard(
    joke: Joke,
    dark: Boolean,
    density: CardDensity,
    cornerRadiusDp: Int,
    isTop: Boolean,
    revealed: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = CategoryPalettes[joke.category] ?: CategoryPalettes.getValue(JokeCategory.DadJoke)
    val p = palette.forMode(dark)

    val showSpot = density != CardDensity.Compact
    val padTop = when (density) {
        CardDensity.Compact -> 22.dp
        CardDensity.Regular -> 26.dp
        CardDensity.Comfy -> 32.dp
    }
    val setupSize = when (density) {
        CardDensity.Compact -> 26.sp
        CardDensity.Regular -> 28.sp
        CardDensity.Comfy -> 32.sp
    }
    val punchSize = when (density) {
        CardDensity.Compact -> 22.sp
        CardDensity.Regular -> 24.sp
        CardDensity.Comfy -> 26.sp
    }

    val washAlpha = if (dark) 0.13f else 0.2f

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(cornerRadiusDp.dp))
            .background(p.bg)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(p.chip.copy(alpha = washAlpha), Color.Transparent),
                        center = Offset(size.width * 0.8f, 0f),
                        radius = size.width.coerceAtLeast(1f),
                    ),
                )
            },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 22.dp, top = padTop),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CategoryChip(joke.category, dark, p)
                LikePill(joke.likes, dark, p.ink)
            }

            if (showSpot) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = if (density == CardDensity.Comfy) 28.dp else 18.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    SpotMark(joke.category, p, dark)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
                    .padding(
                        start = 28.dp,
                        end = 28.dp,
                        top = if (showSpot) 20.dp else 28.dp,
                        bottom = 8.dp,
                    ),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = joke.setup,
                        color = p.ink,
                        fontSize = setupSize,
                        fontWeight = FontWeight.Medium,
                        lineHeight = setupSize * 1.18f,
                        letterSpacing = (-0.4).sp,
                    )

                    Spacer(Modifier.height(18.dp))

                    PunchlineReveal(
                        text = joke.punchline,
                        color = p.ink,
                        fontSize = punchSize,
                        revealed = revealed,
                    )
                }

                if (!revealed && isTop) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                    ) {
                        TapHintPill(p.ink, dark)
                    }
                }
            }
        }
    }
}

@Composable
private fun PunchlineReveal(text: String, color: Color, fontSize: androidx.compose.ui.unit.TextUnit, revealed: Boolean) {
    val opacity by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "punch-opacity",
    )
    val translationDp by animateFloatAsState(
        targetValue = if (revealed) 0f else 6f,
        animationSpec = tween(durationMillis = 350),
        label = "punch-translation",
    )
    val blurRadius by animateFloatAsState(
        targetValue = if (revealed) 0f else 8f,
        animationSpec = tween(durationMillis = 400),
        label = "punch-blur",
    )

    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = FontWeight.SemiBold,
        lineHeight = fontSize * 1.25f,
        letterSpacing = (-0.3).sp,
        modifier = Modifier
            .graphicsLayer {
                alpha = opacity
                translationY = translationDp.dp.toPx()
            }
            .then(if (blurRadius > 0.1f) Modifier.blur(blurRadius.dp) else Modifier),
    )
}

@Composable
private fun CategoryChip(category: JokeCategory, dark: Boolean, p: CategoryColors) {
    val bg = if (dark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.7f)
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(p.chip),
        )
        Text(
            text = category.label,
            color = p.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.3.sp,
        )
    }
}

@Composable
private fun LikePill(count: Int, dark: Boolean, ink: Color) {
    val bg = if (dark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.7f)
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(start = 8.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val path = Path().apply {
                // Heart in 24x24 viewport, scaled to size
                val s = size.minDimension / 24f
                fun mx(x: Float, y: Float) = Offset(x * s, y * s)
                val pts = listOf(
                    mx(12f, 21f), mx(4.5f, 11.7f), mx(2.5f, 8.5f),
                    mx(6.5f, 5f), mx(12f, 8f), mx(17.5f, 5f),
                    mx(21.5f, 11.7f), mx(12f, 21f),
                )
                moveTo(pts[0].x, pts[0].y)
                pts.drop(1).forEach { lineTo(it.x, it.y) }
                close()
            }
            drawPath(path, color = ink.copy(alpha = 0.85f))
        }
        Text(
            text = formatLikes(count),
            color = ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun TapHintPill(ink: Color, dark: Boolean) {
    val transition = rememberInfiniteTransition(label = "tap-hint")
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "tap-hint-bob",
    )
    // Replicate the keyframes: 0,100% => 0/.85; 50% => -3/1
    val phase = bob
    val tri = if (phase < 0.5f) phase * 2f else (1f - phase) * 2f
    val translationY = -3f * tri
    val alpha = 0.85f + 0.15f * tri

    val bg = if (dark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.65f)

    Row(
        modifier = Modifier
            .graphicsLayer {
                this.translationY = translationY.dp.toPx()
                this.alpha = alpha
            }
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val r = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = ink.copy(alpha = 0.7f),
                radius = r - 1.dp.toPx(),
                center = center,
                style = Stroke(width = 1.6.dp.toPx()),
            )
            drawCircle(
                color = ink.copy(alpha = 0.7f),
                radius = (size.minDimension / 24f) * 2.5f,
                center = center,
            )
        }
        Text(
            text = "Tap to reveal punchline",
            color = ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SpotMark(category: JokeCategory, p: CategoryColors, dark: Boolean) {
    Canvas(modifier = Modifier.size(120.dp)) {
        val s = size.minDimension / 120f
        fun a(alpha: Float): Color = p.chip.copy(alpha = alpha)
        when (category) {
            JokeCategory.DadJoke -> {
                drawCircle(color = a(0.22f), radius = 54f * s, center = Offset(60f * s, 60f * s))
                drawCircle(color = a(0.35f), radius = 32f * s, center = Offset(60f * s, 60f * s))
            }
            JokeCategory.Pun -> {
                drawRoundRectScaled(a(0.22f), 18f, 18f, 84f, 84f, 22f, s)
                drawRoundRectScaled(a(0.40f), 38f, 38f, 44f, 44f, 14f, s)
            }
            JokeCategory.Riddle -> {
                val outer = Path().apply {
                    moveTo(60f * s, 12f * s)
                    lineTo(108f * s, 60f * s)
                    lineTo(60f * s, 108f * s)
                    lineTo(12f * s, 60f * s)
                    close()
                }
                drawPath(outer, a(0.22f))
                val inner = Path().apply {
                    moveTo(60f * s, 36f * s)
                    lineTo(84f * s, 60f * s)
                    lineTo(60f * s, 84f * s)
                    lineTo(36f * s, 60f * s)
                    close()
                }
                drawPath(inner, a(0.40f))
            }
            JokeCategory.OneLiner -> {
                drawRoundRectScaled(a(0.22f), 14f, 32f, 62f, 14f, 7f, s)
                drawRoundRectScaled(a(0.40f), 14f, 54f, 92f, 14f, 7f, s)
                drawRoundRectScaled(a(0.22f), 14f, 76f, 44f, 14f, 7f, s)
            }
            JokeCategory.Tech -> {
                drawCircle(
                    color = a(0.40f),
                    radius = 38f * s,
                    center = Offset(60f * s, 60f * s),
                    style = Stroke(width = 6f * s),
                )
                drawCircle(color = a(0.50f), radius = 14f * s, center = Offset(60f * s, 60f * s))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRoundRectScaled(
    color: Color, x: Float, y: Float, w: Float, h: Float, radius: Float, scale: Float,
) {
    drawRoundRect(
        color = color,
        topLeft = Offset(x * scale, y * scale),
        size = Size(w * scale, h * scale),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * scale, radius * scale),
    )
}
