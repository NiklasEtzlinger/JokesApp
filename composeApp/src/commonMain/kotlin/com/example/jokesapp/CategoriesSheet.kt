package com.example.jokesapp

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SheetEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

@Composable
fun CategoriesSheet(
    open: Boolean,
    onClose: () -> Unit,
    theme: JokeTheme,
    accent: Color,
    selected: CategoryFilter,
    onSelect: (CategoryFilter) -> Unit,
    allJokes: List<Joke>,
) {
    val anim by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = SheetEasing),
        label = "categories-sheet",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if (anim > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f * anim))
                    .clickable(
                        enabled = open,
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                    ) { onClose() },
            )
        }

        var sheetHeightPx by remember { mutableStateOf(0) }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer { translationY = (1f - anim) * sheetHeightPx }
                .onSizeChanged { sheetHeightPx = it.height }
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(theme.surfaceContainer)
                .padding(bottom = 28.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .align(Alignment.CenterHorizontally)
                    .width(32.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(theme.outlineVariant.copy(alpha = 0.5f)),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Categories",
                        color = theme.onSurface,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = (-0.2).sp,
                    )
                    Text(
                        text = "Pick what you're in the mood for",
                        color = theme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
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

            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                CategoryRow(
                    title = "All Jokes",
                    subtitle = "${allJokes.size} jokes across every category",
                    dot = accent,
                    selected = selected == CategoryFilter.All,
                    theme = theme,
                    onClick = { onSelect(CategoryFilter.All) },
                )

                JokeCategory.entries.forEach { cat ->
                    val palette = CategoryPalettes.getValue(cat).light
                    val count = allJokes.count { it.category == cat }
                    CategoryRow(
                        title = cat.label,
                        subtitle = "$count ${if (count == 1) "joke" else "jokes"}",
                        dot = palette.chip,
                        selected = selected is CategoryFilter.One && selected.category == cat,
                        theme = theme,
                        onClick = { onSelect(CategoryFilter.One(cat)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryRow(
    title: String,
    subtitle: String,
    dot: Color,
    selected: Boolean,
    theme: JokeTheme,
    onClick: () -> Unit,
) {
    val rowBg = if (selected) theme.surfaceContainerHigh else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(dot.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(dot),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = theme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = theme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(theme.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = JokeIcons.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(theme.surfaceContainerHigh),
            )
        }
    }
}
