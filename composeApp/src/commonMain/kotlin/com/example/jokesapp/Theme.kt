package com.example.jokesapp

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class ThemeMode { Light, Dark, System }

@Immutable
data class JokeTheme(
    val dark: Boolean,
    val surface: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val accent: Color,
)

val DefaultAccent = Color(0xFF7C5CFF)

fun jokeTheme(dark: Boolean, accent: Color = DefaultAccent): JokeTheme = if (dark) {
    JokeTheme(
        dark = true,
        surface = Color(0xFF141218),
        surfaceContainer = Color(0xFF211F26),
        surfaceContainerHigh = Color(0xFF2B2930),
        onSurface = Color(0xFFE6E0E9),
        onSurfaceVariant = Color(0xFFCAC4D0),
        outline = Color(0xFF938F99),
        outlineVariant = Color(0xFF49454F),
        accent = accent,
    )
} else {
    JokeTheme(
        dark = false,
        surface = Color(0xFFFBF8FE),
        surfaceContainer = Color(0xFFF4EFF7),
        surfaceContainerHigh = Color(0xFFECE6F0),
        onSurface = Color(0xFF1D1B20),
        onSurfaceVariant = Color(0xFF49454F),
        outline = Color(0xFF79747E),
        outlineVariant = Color(0xFFCAC4D0),
        accent = accent,
    )
}

@Immutable
data class CategoryColors(
    val bg: Color,
    val chip: Color,
    val ink: Color,
)

@Immutable
data class CategoryPalette(
    val light: CategoryColors,
    val dark: CategoryColors,
) {
    fun forMode(dark: Boolean): CategoryColors = if (dark) this.dark else this.light
}

val CategoryPalettes: Map<JokeCategory, CategoryPalette> = mapOf(
    JokeCategory.DadJoke to CategoryPalette(
        light = CategoryColors(Color(0xFFFFF1E0), Color(0xFFF4A261), Color(0xFF5A3A1B)),
        dark  = CategoryColors(Color(0xFF3A2A1A), Color(0xFFF4A261), Color(0xFFFFE7CB)),
    ),
    JokeCategory.Pun to CategoryPalette(
        light = CategoryColors(Color(0xFFE8F0FF), Color(0xFF7AA2F7), Color(0xFF1E3A66)),
        dark  = CategoryColors(Color(0xFF1B2540), Color(0xFF9BB8FF), Color(0xFFD9E4FF)),
    ),
    JokeCategory.Riddle to CategoryPalette(
        light = CategoryColors(Color(0xFFF0EAFF), Color(0xFFA78BFA), Color(0xFF3B2A66)),
        dark  = CategoryColors(Color(0xFF2A1F45), Color(0xFFBCA4FA), Color(0xFFE5DCFF)),
    ),
    JokeCategory.OneLiner to CategoryPalette(
        light = CategoryColors(Color(0xFFE5F6EC), Color(0xFF5BB97D), Color(0xFF1F4A30)),
        dark  = CategoryColors(Color(0xFF1A3526), Color(0xFF7DD49B), Color(0xFFD6F0DD)),
    ),
    JokeCategory.Tech to CategoryPalette(
        light = CategoryColors(Color(0xFFFFE7EE), Color(0xFFE879A2), Color(0xFF5A1F36)),
        dark  = CategoryColors(Color(0xFF3A1B2B), Color(0xFFF09BBE), Color(0xFFFFD9E4)),
    ),
)
