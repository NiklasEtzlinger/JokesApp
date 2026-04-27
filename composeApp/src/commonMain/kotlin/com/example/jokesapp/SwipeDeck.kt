package com.example.jokesapp

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlinx.coroutines.launch

enum class SwipeAction { Haha, Nope, Share }

class DeckController {
    var onAction: ((SwipeAction) -> Unit)? = null
    fun trigger(action: SwipeAction) {
        onAction?.invoke(action)
    }
}

private const val FLY_DISTANCE = 1200f
private const val ROTATION_FACTOR = 0.06f

@Composable
fun SwipeDeck(
    jokes: List<Joke>,
    dark: Boolean,
    density: CardDensity,
    cornerRadiusDp: Int,
    controller: DeckController,
    modifier: Modifier = Modifier,
) {
    if (jokes.isEmpty()) return
    var index by remember { mutableStateOf(0) }
    val revealed = remember { mutableStateMapOf<Int, Boolean>() }
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var totalDrag by remember { mutableStateOf(Offset.Zero) }
    var exiting by remember { mutableStateOf<SwipeAction?>(null) }
    val scope = rememberCoroutineScope()

    val swipeThresholdPx = with(LocalDensity.current) { 110.dp.toPx() }

    fun fly(action: SwipeAction) {
        if (exiting != null) return
        exiting = action
        val targetX = when (action) {
            SwipeAction.Haha -> FLY_DISTANCE
            SwipeAction.Nope -> -FLY_DISTANCE
            SwipeAction.Share -> 0f
        }
        val targetY = if (action == SwipeAction.Share) -FLY_DISTANCE else 0f
        scope.launch {
            launch { offsetX.animateTo(targetX, tween(260)) }
            offsetY.animateTo(targetY, tween(260))
            index = (index + 1) % jokes.size
            totalDrag = Offset.Zero
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)
            exiting = null
        }
    }

    fun release() {
        if (exiting != null) return
        val x = totalDrag.x
        val y = totalDrag.y
        when {
            y < -swipeThresholdPx && abs(y) > abs(x) -> fly(SwipeAction.Share)
            x > swipeThresholdPx -> fly(SwipeAction.Haha)
            x < -swipeThresholdPx -> fly(SwipeAction.Nope)
            else -> {
                totalDrag = Offset.Zero
                scope.launch {
                    launch { offsetX.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) }
                    offsetY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
                }
            }
        }
    }

    SideEffect {
        controller.onAction = ::fly
    }

    Box(modifier = modifier) {
        val visibleCount = (jokes.size - index).coerceAtMost(3).coerceAtLeast(1)
        // Render bottom-up: highest depth first, top last (renders on top)
        for (i in visibleCount - 1 downTo 0) {
            val joke = jokes[(index + i) % jokes.size]
            val isTop = i == 0
            val depth = i

            val baseScale by animateFloatAsState(
                targetValue = 1f - depth * 0.04f,
                animationSpec = tween(260),
                label = "deck-scale-$depth",
            )
            val baseY by animateFloatAsState(
                targetValue = depth * 12f,
                animationSpec = tween(260),
                label = "deck-y-$depth",
            )

            val tx = if (isTop) offsetX.value else 0f
            val ty = if (isTop) offsetY.value else 0f
            val rot = if (isTop) tx * ROTATION_FACTOR else 0f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = tx
                        translationY = baseY + ty
                        rotationZ = rot
                        scaleX = baseScale
                        scaleY = baseScale
                        alpha = if (depth > 1) 0.6f else 1f
                        transformOrigin = TransformOrigin(0.5f, 0.9f)
                    }
                    .then(
                        if (isTop) Modifier
                            .pointerInput(joke.id) {
                                detectTapGestures(
                                    onTap = {
                                        if (exiting == null) revealed[joke.id] = true
                                    },
                                )
                            }
                            .pointerInput(joke.id) {
                                detectDragGestures(
                                    onDragStart = {
                                        if (exiting == null) {
                                            totalDrag = Offset.Zero
                                            scope.launch {
                                                offsetX.stop()
                                                offsetY.stop()
                                            }
                                        }
                                    },
                                    onDragEnd = { release() },
                                    onDragCancel = { release() },
                                    onDrag = { change, drag ->
                                        if (exiting == null) {
                                            totalDrag += drag
                                            val target = totalDrag
                                            scope.launch {
                                                offsetX.snapTo(target.x)
                                                offsetY.snapTo(target.y)
                                            }
                                            change.consume()
                                        }
                                    },
                                )
                            }
                        else Modifier,
                    ),
            ) {
                key(joke.id) {
                    JokeCard(
                        joke = joke,
                        dark = dark,
                        density = density,
                        cornerRadiusDp = cornerRadiusDp,
                        isTop = isTop,
                        revealed = revealed[joke.id] == true,
                    )
                }

                if (isTop) {
                    Stamp(
                        kind = SwipeAction.Haha,
                        opacity = stampOpacity(SwipeAction.Haha, offsetX.value, offsetY.value, exiting, swipeThresholdPx),
                        dark = dark,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = 28.dp, y = 36.dp),
                    )
                    Stamp(
                        kind = SwipeAction.Nope,
                        opacity = stampOpacity(SwipeAction.Nope, offsetX.value, offsetY.value, exiting, swipeThresholdPx),
                        dark = dark,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-28).dp, y = 36.dp),
                    )
                    Stamp(
                        kind = SwipeAction.Share,
                        opacity = stampOpacity(SwipeAction.Share, offsetX.value, offsetY.value, exiting, swipeThresholdPx),
                        dark = dark,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = 28.dp),
                    )
                }
            }
        }
    }
}

private fun stampOpacity(
    kind: SwipeAction,
    sx: Float,
    sy: Float,
    exiting: SwipeAction?,
    threshold: Float,
): Float {
    if (exiting != null) return if (exiting == kind) 1f else 0f
    return when (kind) {
        SwipeAction.Haha -> if (sx > 0 && sx > abs(sy)) (sx / threshold).coerceIn(0f, 1f) else 0f
        SwipeAction.Nope -> if (sx < 0 && abs(sx) > abs(sy)) (-sx / threshold).coerceIn(0f, 1f) else 0f
        SwipeAction.Share -> if (sy < 0 && abs(sy) > abs(sx)) (-sy / threshold).coerceIn(0f, 1f) else 0f
    }
}

@Composable
private fun Stamp(
    kind: SwipeAction,
    opacity: Float,
    dark: Boolean,
    modifier: Modifier = Modifier,
) {
    val (label, color, tilt) = when (kind) {
        SwipeAction.Haha -> Triple("HAHA", Color(0xFF22A06B), -14f)
        SwipeAction.Nope -> Triple("NOPE", Color(0xFFE04A5E), 14f)
        SwipeAction.Share -> Triple("SHARE", Color(0xFF7AA2F7), -4f)
    }
    val bg = if (dark) Color.Black.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.55f)
    Box(
        modifier = modifier
            .graphicsLayer {
                rotationZ = tilt
                this.alpha = opacity
            }
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(width = 3.5.dp, color = color, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
        )
    }
}
