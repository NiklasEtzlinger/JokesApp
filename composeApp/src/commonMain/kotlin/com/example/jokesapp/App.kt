package com.example.jokesapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
@Preview
fun App() {
    var themeMode by remember { mutableStateOf(ThemeMode.System) }
    val systemDark = isSystemInDarkTheme()
    val dark = when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.System -> systemDark
    }
    val theme = remember(dark) { jokeTheme(dark) }
    val accent = theme.accent

    val colorScheme = if (dark) {
        darkColorScheme(
            primary = accent,
            background = theme.surface,
            surface = theme.surface,
            onSurface = theme.onSurface,
        )
    } else {
        lightColorScheme(
            primary = accent,
            background = theme.surface,
            surface = theme.surface,
            onSurface = theme.onSurface,
        )
    }

    var settingsOpen by remember { mutableStateOf(false) }
    var categoriesOpen by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf<CategoryFilter>(CategoryFilter.All) }
    val deckController = remember { DeckController() }
    val filteredJokes = remember(filter) { Jokes.filteredBy(filter) }

    MaterialTheme(colorScheme = colorScheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(theme.surface),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeContentPadding(),
            ) {
                TopBar(
                    theme = theme,
                    accent = accent,
                    onSettings = { settingsOpen = true },
                    onCategories = { categoriesOpen = true },
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp),
                ) {
                    key(filter) {
                        SwipeDeck(
                            jokes = filteredJokes,
                            dark = dark,
                            density = CardDensity.Regular,
                            cornerRadiusDp = 28,
                            controller = deckController,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                ActionBar(theme = theme, controller = deckController)

                Spacer(Modifier.height(28.dp))
            }

            SettingsSheet(
                open = settingsOpen,
                onClose = { settingsOpen = false },
                theme = theme,
                themeMode = themeMode,
                onThemeChange = { themeMode = it },
                accent = accent,
            )

            CategoriesSheet(
                open = categoriesOpen,
                onClose = { categoriesOpen = false },
                theme = theme,
                accent = accent,
                selected = filter,
                onSelect = {
                    filter = it
                    categoriesOpen = false
                },
                allJokes = Jokes,
            )
        }
    }
}

@Composable
private fun TopBar(
    theme: JokeTheme,
    accent: Color,
    onSettings: () -> Unit,
    onCategories: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TopBarIconButton(
            theme = theme,
            icon = JokeIcons.Settings,
            description = "Settings",
            onClick = onSettings,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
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
                    text = "J",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = "Jokes",
                color = theme.onSurface,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.3).sp,
            )
        }

        TopBarIconButton(
            theme = theme,
            icon = JokeIcons.Categories,
            description = "Categories",
            onClick = onCategories,
        )
    }
}

@Composable
private fun TopBarIconButton(
    theme: JokeTheme,
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(theme.surfaceContainer)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = theme.onSurface,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun ActionBar(theme: JokeTheme, controller: DeckController) {
    val dislikeBg = if (theme.dark) Color(0xFF3A2329) else Color(0xFFFFE0E4)
    val dislikeInk = if (theme.dark) Color(0xFFFFB4BC) else Color(0xFFB3261E)
    val likeBg = if (theme.dark) Color(0xFF1F3A28) else Color(0xFFD9F5E0)
    val likeInk = if (theme.dark) Color(0xFF7DD49B) else Color(0xFF1F7A3A)
    val shareBg = theme.surfaceContainer
    val shareInk = theme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(22.dp, alignment = Alignment.CenterHorizontally),
    ) {
        CircleActionButton(
            size = 56.dp,
            bg = dislikeBg,
            iconTint = dislikeInk,
            icon = JokeIcons.ThumbDown,
            iconSize = 24.dp,
            label = "Dislike",
            onClick = { controller.trigger(SwipeAction.Nope) },
        )
        CircleActionButton(
            size = 48.dp,
            bg = shareBg,
            iconTint = shareInk,
            icon = JokeIcons.Share,
            iconSize = 22.dp,
            label = "Share",
            onClick = { controller.trigger(SwipeAction.Share) },
        )
        CircleActionButton(
            size = 64.dp,
            bg = likeBg,
            iconTint = likeInk,
            icon = JokeIcons.HeartFilled,
            iconSize = 26.dp,
            label = "Like",
            onClick = { controller.trigger(SwipeAction.Haha) },
        )
    }
}

@Composable
private fun CircleActionButton(
    size: Dp,
    bg: Color,
    iconTint: Color,
    icon: ImageVector,
    iconSize: Dp,
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}
