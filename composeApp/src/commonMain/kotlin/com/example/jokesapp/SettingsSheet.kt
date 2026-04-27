package com.example.jokesapp

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SheetEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

@Composable
fun SettingsSheet(
    open: Boolean,
    onClose: () -> Unit,
    theme: JokeTheme,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    accent: Color,
) {

    var showPremiumPaywall by remember { mutableStateOf(false) }

    val anim by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = SheetEasing),
        label = "settings-sheet",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if (anim > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f * anim))
                    .clickable(enabled = open, indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onClose() },
            )
        }

        var sheetHeightPx by remember { mutableStateOf(0) }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = (1f - anim) * sheetHeightPx
                }
                .onSizeChanged { sheetHeightPx = it.height }
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(theme.surfaceContainer)
                .padding(bottom = 28.dp),
        ) {
            // Drag handle
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .align(Alignment.CenterHorizontally)
                    .width(32.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(theme.outlineVariant.copy(alpha = 0.5f)),
            )

            // Title row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Settings",
                    color = theme.onSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.2).sp,
                )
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

            // Premium Upgrade Button
            Row(
                modifier = Modifier
                    .padding(start = 12.dp, end = 12.dp, top = 0.dp, bottom = 8.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accent, accent.copy(alpha = 0.7f)),
                        )
                    )
                    .clickable(onClick = { showPremiumPaywall = true })
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "✨",
                        fontSize = 20.sp,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Get Premium",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Unlock all jokes & remove ads",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                    )
                }

                Icon(
                    imageVector = JokeIcons.ChevronRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp),
                )
            }

            // Appearance section
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp)) {
                Text(
                    text = "APPEARANCE",
                    color = theme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                )
                Spacer(Modifier.height(10.dp))
                ThemeSegmented(
                    current = themeMode,
                    onChange = onThemeChange,
                    theme = theme,
                    accent = accent,
                )
            }

            Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp)) {
                SettingRow(
                    icon = JokeIcons.Person,
                    label = "Like the app?",
                    sub = "Leave a review in the App Store!",
                    theme = theme,
                )
                SettingRow(
                    icon = JokeIcons.Person,
                    label = "Language",
                    sub = "Select your language",
                    theme = theme,
                )
                SettingRow(
                    icon = JokeIcons.Palette,
                    label = "Problems or Issues?",
                    sub = "Help & Support",
                    theme = theme,
                )
                SettingRow(
                    icon = JokeIcons.Info,
                    label = "Legal",
                    sub = "Privacy Policy | Terms & Conditions",
                    theme = theme,
                )
            }
        }

        PremiumPaywallSheet(
            show = showPremiumPaywall,
            onClose = { showPremiumPaywall = false },
            theme = theme,
            accent = accent,
        )
    }
}

@Composable
private fun ThemeSegmented(
    current: ThemeMode,
    onChange: (ThemeMode) -> Unit,
    theme: JokeTheme,
    accent: Color,
) {
    val modes = ThemeMode.values()
    val selectedIndex = modes.indexOf(current).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(theme.surfaceContainerHigh)
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / modes.size

        val pillOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = tween(durationMillis = 300, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)),
            label = "pill-offset"
        )

        Box(
            modifier = Modifier
                .width(segmentWidth)
                .height(38.dp)
                .offset(x = pillOffset)
                .clip(RoundedCornerShape(999.dp))
                .background(accent)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            modes.forEach { mode ->
                val active = current == mode
                val fgColor by animateColor(if (active) Color.White else theme.onSurface)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = { onChange(mode) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = when (mode) {
                            ThemeMode.Light -> "Light"
                            ThemeMode.Dark -> "Dark"
                            ThemeMode.System -> "System"
                        },
                        color = fgColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun animateColor(target: Color): androidx.compose.runtime.State<Color> =
    androidx.compose.animation.animateColorAsState(targetValue = target, animationSpec = tween(200), label = "seg-color")

@Composable
private fun SettingRow(
    icon: ImageVector,
    label: String,
    sub: String,
    theme: JokeTheme,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = {})
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(theme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = theme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = theme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = sub,
                color = theme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
        Icon(
            imageVector = JokeIcons.ChevronRight,
            contentDescription = null,
            tint = theme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
