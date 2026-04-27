package com.example.jokesapp

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun Onboarding(
    theme: JokeTheme,
    accent: Color,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableIntStateOf(0) }
    var direction by remember { mutableIntStateOf(1) }
    val go: (Int) -> Unit = { next ->
        direction = if (next > step) 1 else -1
        step = next
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.surface),
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                val fwd = direction > 0
                (slideInHorizontally(animationSpec = tween(350)) { full ->
                    if (fwd) full else -full
                } + fadeIn(tween(220))).togetherWith(
                    slideOutHorizontally(animationSpec = tween(350)) { full ->
                        if (fwd) -full / 4 else full / 4
                    } + fadeOut(tween(220)),
                )
            },
            label = "onboarding-step",
            modifier = Modifier.fillMaxSize(),
        ) { current ->
            when (current) {
                0 -> WelcomeScreen(theme = theme, accent = accent, onNext = { go(1) })
                1 -> SwipeDemoScreen(
                    theme = theme,
                    accent = accent,
                    onNext = { go(2) },
                    onBack = { go(0) },
                )
                2 -> ReadyScreen(theme = theme, accent = accent, onStart = onComplete)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .safeContentPadding()
                .padding(top = 16.dp),
        ) {
            StepIndicator(
                step = step,
                total = 3,
                accent = accent,
                outline = theme.outlineVariant,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun StepIndicator(
    step: Int,
    total: Int,
    accent: Color,
    outline: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(total) { i ->
            val active = i == step
            val width by animateDpAsState(
                targetValue = if (active) 22.dp else 6.dp,
                animationSpec = tween(300),
                label = "indicator-$i",
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (active) accent else outline.copy(alpha = 0.6f)),
            )
        }
    }
}

// ── 1. Welcome screen ────────────────────────────────────────────

@Composable
private fun WelcomeScreen(
    theme: JokeTheme,
    accent: Color,
    onNext: () -> Unit,
) {
    var phase by remember { mutableIntStateOf(0) }
    val ctaAlpha by animateFloatAsState(
        targetValue = if (phase >= 2) 1f else 0f,
        animationSpec = tween(500),
        label = "cta-alpha",
    )
    val ctaTranslate by animateFloatAsState(
        targetValue = if (phase >= 2) 0f else 12f,
        animationSpec = tween(500),
        label = "cta-translate",
    )

    val infinite = rememberInfiniteTransition(label = "welcome-float")
    val floatA by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float-a",
    )
    val floatB by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float-b",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
            .padding(start = 32.dp, end = 32.dp, top = 64.dp, bottom = 32.dp),
    ) {
        // Floating accent shapes
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = 70.dp)
                .size(180.dp)
                .graphicsLayer { translationY = (floatA - 0.5f) * 24f }
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.2f), Color.Transparent),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.minDimension * 0.7f,
                        ),
                        radius = size.minDimension / 2f,
                    )
                },
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-30).dp, y = (-200).dp)
                .size(140.dp)
                .graphicsLayer { translationY = (floatB - 0.5f) * 28f }
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.13f), Color.Transparent),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.minDimension * 0.7f,
                        ),
                        radius = size.minDimension / 2f,
                    )
                },
        )

        Column(modifier = Modifier.align(Alignment.TopStart).padding(top = 60.dp)) {
            // Gradient J badge
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accent, accent.copy(alpha = 0.66f)),
                            start = Offset.Zero,
                            end = Offset.Infinite,
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "F",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(28.dp))

            TypedText(
                text = "Welcome to Funtastic.",
                speedMs = 70,
                onDone = { if (phase < 1) phase = 1 },
                style = TextStyle(
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-1.2).sp,
                    lineHeight = 46.sp,
                    color = theme.onSurface,
                ),
            )

            if (phase >= 1) {
                Spacer(Modifier.height(18.dp))
                TypedText(
                    text = "A daily dose of laughter, one swipe at a time.",
                    speedMs = 28,
                    onDone = { if (phase < 2) phase = 2 },
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 25.sp,
                        color = theme.onSurfaceVariant,
                    ),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = ctaAlpha
                    translationY = ctaTranslate.dp.toPx()
                },
        ) {
            PillButton(text = "Get started", accent = accent, onClick = onNext)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "No account needed — just laughs.",
                color = theme.onSurfaceVariant,
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

// ── 2. Swipe demo screen ─────────────────────────────────────────

private enum class DemoDirection { Idle, Right, Left }

@Composable
private fun SwipeDemoScreen(
    theme: JokeTheme,
    accent: Color,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(1700)
            step = (step + 1) % 4
        }
    }
    val direction = when (step) {
        1 -> DemoDirection.Right
        3 -> DemoDirection.Left
        else -> DemoDirection.Idle
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
            .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 24.dp),
    ) {
        Text(
            text = "How it works",
            color = theme.onSurface,
            fontSize = 30.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.6).sp,
            lineHeight = 33.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Swipe to react. Tap a card to reveal the punchline.",
            color = theme.onSurfaceVariant,
            fontSize = 15.sp,
        )

        Spacer(Modifier.height(22.dp))

        // Card stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            DemoCard(direction = direction, modifier = Modifier.fillMaxSize())

            // Side direction arrows
            DemoChevron(
                pointingRight = false,
                color = Color(0xFFE04A5E),
                active = direction == DemoDirection.Left,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (-8).dp),
            )
            DemoChevron(
                pointingRight = true,
                color = Color(0xFF22A06B),
                active = direction == DemoDirection.Right,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 8.dp),
            )
        }

        Spacer(Modifier.height(16.dp))

        // Legend
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LegendRow(
                theme = theme,
                tileBg = if (theme.dark) Color(0xFF3A2329) else Color(0xFFFFE0E4),
                arrowColor = if (theme.dark) Color(0xFFFFB4BC) else Color(0xFFB3261E),
                pointingRight = false,
                title = "Swipe left",
                sub = "Not for me",
            )
            LegendRow(
                theme = theme,
                tileBg = if (theme.dark) Color(0xFF1F3A28) else Color(0xFFD9F5E0),
                arrowColor = if (theme.dark) Color(0xFF7DD49B) else Color(0xFF1F7A3A),
                pointingRight = true,
                title = "Swipe right",
                sub = "That's funny!",
            )
        }

        Spacer(Modifier.height(22.dp))

        PillButton(text = "Got it", accent = accent, onClick = onNext)
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Back",
                color = theme.onSurfaceVariant,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun DemoCard(direction: DemoDirection, modifier: Modifier = Modifier) {
    val palette = CategoryPalettes.getValue(JokeCategory.DadJoke).light
    val targetX = when (direction) {
        DemoDirection.Right -> 220f
        DemoDirection.Left -> -220f
        DemoDirection.Idle -> 0f
    }
    val animX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = tween(durationMillis = 550, easing = EaseInOut),
        label = "demo-x",
    )
    val animOpacity by animateFloatAsState(
        targetValue = if (direction == DemoDirection.Idle) 1f else 0.4f,
        animationSpec = tween(350),
        label = "demo-opacity",
    )
    val hahaAlpha by animateFloatAsState(
        targetValue = if (direction == DemoDirection.Right) 1f else 0f,
        animationSpec = tween(250),
        label = "demo-haha",
    )
    val nopeAlpha by animateFloatAsState(
        targetValue = if (direction == DemoDirection.Left) 1f else 0f,
        animationSpec = tween(250),
        label = "demo-nope",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = animX
                rotationZ = animX * 0.06f
                alpha = animOpacity
                transformOrigin = TransformOrigin(0.5f, 0.9f)
            }
            .clip(RoundedCornerShape(28.dp))
            .background(palette.bg)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(palette.chip.copy(alpha = 0.2f), Color.Transparent),
                        center = Offset(size.width * 0.8f, 0f),
                        radius = size.width.coerceAtLeast(1f),
                    ),
                )
            }
            .padding(horizontal = 22.dp, vertical = 24.dp),
    ) {
        // Chip
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.7f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(palette.chip),
            )
            Text(
                text = "Dad Joke",
                color = palette.ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        // Setup + punchline (always shown in demo)
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Why did the scarecrow win an award?",
                color = palette.ink,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.4).sp,
                lineHeight = 31.sp,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Because he was outstanding in his field.",
                color = palette.ink,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.3).sp,
                lineHeight = 28.sp,
            )
        }

        // HAHA stamp
        StampLabel(
            label = "HAHA",
            color = Color(0xFF22A06B),
            tilt = -12f,
            modifier = Modifier
                .align(Alignment.TopStart)
                .graphicsLayer { alpha = hahaAlpha },
        )
        // NOPE stamp
        StampLabel(
            label = "NOPE",
            color = Color(0xFFE04A5E),
            tilt = 12f,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .graphicsLayer { alpha = nopeAlpha },
        )
    }
}

@Composable
private fun StampLabel(label: String, color: Color, tilt: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = tilt }
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.55f))
            .drawBehind {
                drawRoundRect(
                    color = color,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp,
        )
    }
}

@Composable
private fun DemoChevron(
    pointingRight: Boolean,
    color: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val opacity by animateFloatAsState(
        targetValue = if (active) 1f else 0.35f,
        animationSpec = tween(300),
        label = "chevron-alpha",
    )
    Canvas(
        modifier = modifier
            .size(22.dp)
            .graphicsLayer { alpha = opacity },
    ) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            if (pointingRight) {
                moveTo(w * (10f / 24f), h * (6f / 24f))
                lineTo(w * (16f / 24f), h * 0.5f)
                lineTo(w * (10f / 24f), h * (18f / 24f))
            } else {
                moveTo(w * (14f / 24f), h * (6f / 24f))
                lineTo(w * (8f / 24f), h * 0.5f)
                lineTo(w * (14f / 24f), h * (18f / 24f))
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 2.4.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round,
            ),
        )
    }
}

@Composable
private fun LegendRow(
    theme: JokeTheme,
    tileBg: Color,
    arrowColor: Color,
    pointingRight: Boolean,
    title: String,
    sub: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.surfaceContainer)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tileBg),
            contentAlignment = Alignment.Center,
        ) {
            DemoChevron(
                pointingRight = pointingRight,
                color = arrowColor,
                active = true,
                modifier = Modifier.size(18.dp),
            )
        }
        Column {
            Text(
                text = title,
                color = theme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = sub,
                color = theme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
    }
}

// ── 3. Ready screen ──────────────────────────────────────────────

@Composable
private fun ReadyScreen(
    theme: JokeTheme,
    accent: Color,
    onStart: () -> Unit,
) {
    var progress by remember { mutableStateOf(0f) }
    var done by remember { mutableStateOf(false) }
    val durationMs = 5000L

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        var current = start
        while (!done) {
            current = withFrameNanos { it }
            val elapsedMs = (current - start) / 1_000_000.0
            val t = (elapsedMs / durationMs).coerceIn(0.0, 1.0).toFloat()
            progress = t
            if (t >= 1f) {
                done = true
                progress = 1f
            }
        }
    }

    val messages = listOf(
        "Warming up the punchlines…",
        "Polishing dad jokes…",
        "Almost there…",
    )
    val msgIdx by remember(progress, done) {
        derivedStateOf {
            if (done) -1 else (progress * messages.size).toInt().coerceAtMost(messages.size - 1)
        }
    }

    val ctaAlpha by animateFloatAsState(
        targetValue = if (done) 1f else 0f,
        animationSpec = tween(durationMillis = 500, delayMillis = 150),
        label = "ready-cta-alpha",
    )
    val ctaTranslate by animateFloatAsState(
        targetValue = if (done) 0f else 14f,
        animationSpec = tween(durationMillis = 500, delayMillis = 150),
        label = "ready-cta-translate",
    )
    val barAlpha by animateFloatAsState(
        targetValue = if (done) 0f else 1f,
        animationSpec = tween(durationMillis = 350, delayMillis = 150),
        label = "ready-bar-alpha",
    )

    val faceScale by animateFloatAsState(
        targetValue = if (done) 1.06f else 1f,
        animationSpec = tween(600, easing = EaseInOut),
        label = "face-scale",
    )
    val infinite = rememberInfiniteTransition(label = "ready-breath")
    val breath by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
            .padding(start = 32.dp, end = 32.dp, top = 48.dp, bottom = 32.dp),
    ) {
        val parentHeight = maxHeight

        // Confetti — only after done
        if (done) {
            val confettiColors = listOf(
                accent,
                Color(0xFFF4A261),
                Color(0xFF7AA2F7),
                Color(0xFF5BB97D),
                Color(0xFFE879A2),
                Color(0xFFA78BFA),
            )
            repeat(16) { i ->
                ConfettiPiece(
                    index = i,
                    color = confettiColors[i % confettiColors.size],
                    fallHeightDp = parentHeight + 80.dp,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .graphicsLayer {
                        scaleX = if (done) faceScale else breath
                        scaleY = if (done) faceScale else breath
                    },
                contentAlignment = Alignment.Center,
            ) {
                SmileyFace(accent = accent)
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = if (done) "Ready to start laughing?" else "Loading jokes",
                textAlign = TextAlign.Center,
                color = theme.onSurface,
                fontSize = 32.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.8).sp,
                lineHeight = 35.sp,
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = if (done) {
                    "A fresh batch is waiting. Hope you brought your sense of humor."
                } else {
                    messages[msgIdx.coerceIn(0, messages.size - 1)]
                },
                textAlign = TextAlign.Center,
                color = theme.onSurfaceVariant,
                fontSize = 15.sp,
                lineHeight = 21.sp,
            )

            Spacer(Modifier.height(28.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .width(220.dp)
                    .height(6.dp)
                    .graphicsLayer { alpha = barAlpha }
                    .clip(RoundedCornerShape(999.dp))
                    .background(theme.surfaceContainerHigh),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(accent, accent.copy(alpha = 0.8f)),
                            ),
                        ),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "${(progress * 100).toInt()}%",
                color = theme.onSurfaceVariant,
                fontSize = 12.sp,
                modifier = Modifier.graphicsLayer { alpha = barAlpha * 0.8f },
            )
        }

        // CTA
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = ctaAlpha
                    translationY = ctaTranslate.dp.toPx()
                },
        ) {
            PillButton(text = "Let's go", accent = accent, onClick = {
                if (done) onStart()
            })
        }
    }
}

@Composable
private fun SmileyFace(accent: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent, accent.copy(alpha = 0.6f)),
                        center = Offset(size.width * 0.35f, size.height * 0.35f),
                        radius = size.minDimension,
                    ),
                )
            },
    ) {
        val w = size.width
        val h = size.height
        val faceRadius = w * (26f / 64f)
        val center = Offset(w / 2f, h / 2f)

        drawCircle(
            color = Color.White.copy(alpha = 0.95f),
            radius = faceRadius,
            center = center,
        )

        // Eyes
        drawCircle(
            color = accent,
            radius = w * (3f / 64f),
            center = Offset(w * (24f / 64f), h * (27f / 64f)),
        )
        drawCircle(
            color = accent,
            radius = w * (3f / 64f),
            center = Offset(w * (40f / 64f), h * (27f / 64f)),
        )

        // Smile
        val mouth = Path().apply {
            moveTo(w * (20f / 64f), h * (38f / 64f))
            cubicTo(
                w * (24f / 64f), h * (45f / 64f),
                w * (40f / 64f), h * (45f / 64f),
                w * (44f / 64f), h * (38f / 64f),
            )
        }
        drawPath(
            path = mouth,
            color = accent,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            ),
        )
    }
}

@Composable
private fun ConfettiPiece(
    index: Int,
    color: Color,
    fallHeightDp: Dp,
) {
    val initialDelay = (index * 110L) % 1600L
    val durationMs = 3200
    val animY = remember { Animatable(-50f) }
    val animRotation = remember { Animatable(0f) }
    val density = LocalDensity.current
    val fallHeightPx = with(density) { fallHeightDp.toPx() }
    val leftFraction = (index * 53) % 100 / 100f

    LaunchedEffect(Unit) {
        delay(initialDelay)
        while (isActive) {
            animY.snapTo(-50f)
            animRotation.snapTo(0f)
            coroutineScope {
                launch {
                    animRotation.animateTo(
                        targetValue = 720f,
                        animationSpec = tween(durationMs, easing = LinearEasing),
                    )
                }
                animY.animateTo(
                    targetValue = fallHeightPx,
                    animationSpec = tween(durationMs, easing = EaseIn),
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val parentWidthPx = with(density) { maxWidth.toPx() }
        val xPx = parentWidthPx * leftFraction
        val shape = if (index % 2 == 1) CircleShape else RoundedCornerShape(2.dp)
        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationX = xPx
                    translationY = animY.value
                    rotationZ = animRotation.value
                }
                .size(10.dp)
                .clip(shape)
                .background(color),
        )
    }
}

// ── Shared widgets ───────────────────────────────────────────────

@Composable
private fun PillButton(text: String, accent: Color, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "pill-scale",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(28.dp))
            .background(accent)
            .clickable(
                onClick = {
                    pressed = true
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
        )
    }
    LaunchedEffect(pressed) {
        if (pressed) {
            delay(140)
            pressed = false
        }
    }
}

@Composable
private fun TypedText(
    text: String,
    speedMs: Long,
    onDone: () -> Unit,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    var charsShown by remember(text) { mutableIntStateOf(0) }
    LaunchedEffect(text) {
        charsShown = 0
        for (i in 1..text.length) {
            delay(speedMs)
            charsShown = i
        }
        onDone()
    }
    val showCaret = charsShown < text.length

    val infinite = rememberInfiniteTransition(label = "caret")
    val caretAlpha by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 900
                1f at 0
                1f at 449
                0f at 450
                0f at 899
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "caret-alpha",
    )

    val caretId = "caret"
    val annotated: AnnotatedString = buildAnnotatedString {
        append(text.take(charsShown))
        appendInlineContent(caretId, "|")
    }
    val caretWidthSp = (style.fontSize.value * 0.07f).coerceAtLeast(1.5f).sp
    val caretHeightEm = 0.95f
    val inlineContent = mapOf(
        caretId to InlineTextContent(
            placeholder = Placeholder(
                width = caretWidthSp,
                height = (style.fontSize.value * caretHeightEm).sp,
                placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (showCaret) style.color.copy(alpha = caretAlpha) else Color.Transparent,
                    ),
            )
        },
    )
    Text(
        text = annotated,
        style = style,
        inlineContent = inlineContent,
        modifier = modifier,
    )
}

// withFrameNanos lives in androidx.compose.runtime
private suspend inline fun withFrameNanos(crossinline onFrame: (frameTimeNanos: Long) -> Long): Long =
    androidx.compose.runtime.withFrameNanos { onFrame(it) }
