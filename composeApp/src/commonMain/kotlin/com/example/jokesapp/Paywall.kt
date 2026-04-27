package com.example.jokesapp

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PaywallEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

@Composable
fun PremiumPaywallSheet(
    show: Boolean,
    onClose: () -> Unit,
    theme: JokeTheme,
    accent: Color,
) {
    val anim by animateFloatAsState(
        targetValue = if (show) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = PaywallEasing),
        label = "paywall-sheet",
    )

    if (!show && anim == 0f) return

    Box(modifier = Modifier.fillMaxSize()) {
        var sheetHeightPx by remember { mutableStateOf(0) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = (1f - anim) * sheetHeightPx * 0.08f
                    alpha = anim
                }
                .onSizeChanged { sheetHeightPx = it.height }
                .background(theme.surfaceContainer)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {},
                ),
        ) {
            // Close button row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, top = 50.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = JokeIcons.Close,
                        contentDescription = "Close",
                        tint = theme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Scrollable content area
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val imageAreaHeight = maxHeight / 3f
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    // Hero image area — 1/3 of the scrollable area
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(imageAreaHeight)
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(36.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(accent, accent.copy(alpha = 0.55f)),
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "✨",
                                fontSize = 72.sp,
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "Premium",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        textAlign = TextAlign.Center,
                        color = theme.onSurface,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Pay once, infinite laughs.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp),
                        textAlign = TextAlign.Center,
                        color = theme.onSurfaceVariant,
                        fontSize = 14.sp,
                    )

                    Spacer(Modifier.height(20.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp),
                    ) {
                        BenefitRow(
                            icon = JokeIcons.Categories,
                            label = "Unlock all jokes",
                            sub = "Get access to every category and joke",
                            theme = theme,
                            accent = accent,
                        )
                        Spacer(Modifier.height(8.dp))
                        BenefitRow(
                            icon = JokeIcons.Check,
                            label = "Remove Ads",
                            sub = "Enjoy a clean, distraction-free experience",
                            theme = theme,
                            accent = accent,
                        )
                        Spacer(Modifier.height(8.dp))
                        BenefitRow(
                            icon = JokeIcons.HeartFilled,
                            label = "Access liked jokes",
                            sub = "Save and revisit your favorites anytime",
                            theme = theme,
                            accent = accent,
                        )
                        Spacer(Modifier.height(8.dp))
                        BenefitRow(
                            icon = JokeIcons.HeartFilled,
                            label = "Future updates",
                            sub = "Be first to enjoy new features",
                            theme = theme,
                            accent = accent,
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }

            // Pinned bottom section
            PaywallBottomSection(
                theme = theme,
                accent = accent,
                onPurchase = { /* TODO: hook up billing */ },
                onRestore = { /* TODO: hook up billing */ },
                onTerms = { /* TODO: hook up legal screen */ },
            )
        }
    }
}

@Composable
private fun BenefitRow(
    icon: ImageVector,
    label: String,
    sub: String,
    theme: JokeTheme,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.surfaceContainerHigh)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = theme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = sub,
                color = theme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun PaywallBottomSection(
    theme: JokeTheme,
    accent: Color,
    onPurchase: () -> Unit,
    onRestore: () -> Unit,
    onTerms: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.surfaceContainer)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(theme.outlineVariant.copy(alpha = 0.4f)),
        )
        Spacer(Modifier.height(14.dp))

        // Purchase button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(accent, accent.copy(alpha = 0.75f)),
                    )
                )
                .clickable(onClick = onPurchase)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Upgrade",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "$ 4.99",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onRestore)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "Restore Purchases",
                    color = theme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onTerms)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "Terms & Conditions",
                    color = theme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
