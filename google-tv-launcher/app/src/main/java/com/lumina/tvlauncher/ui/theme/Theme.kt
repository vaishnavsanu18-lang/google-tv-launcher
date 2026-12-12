package com.lumina.tvlauncher.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import androidx.compose.runtime.Composable

@Immutable
data class LauncherBackdropTheme(
    val id: String,
    val name: String,
    val topColor: Color,
    val middleColor: Color,
    val bottomColor: Color,
    val accentColor: Color,
    val cardSurfaceColor: Color
)

object LauncherThemes {
    val MidnightAurora = LauncherBackdropTheme(
        id = "midnight_aurora",
        name = "Midnight Aurora",
        topColor = Color(0xFF0A1628),
        middleColor = Color(0xFF0F223D),
        bottomColor = Color(0xFF060B14),
        accentColor = Color(0xFF38BDF8),
        cardSurfaceColor = Color(0xFF132033)
    )

    val DeepOcean = LauncherBackdropTheme(
        id = "deep_ocean",
        name = "Deep Ocean",
        topColor = Color(0xFF061A23),
        middleColor = Color(0xFF0B2C3B),
        bottomColor = Color(0xFF040D12),
        accentColor = Color(0xFF2DD4BF),
        cardSurfaceColor = Color(0xFF0F242E)
    )

    val EmberHorizon = LauncherBackdropTheme(
        id = "ember_horizon",
        name = "Ember Horizon",
        topColor = Color(0xFF1F101A),
        middleColor = Color(0xFF2E1624),
        bottomColor = Color(0xFF0B070C),
        accentColor = Color(0xFFFB7185),
        cardSurfaceColor = Color(0xFF24131D)
    )

    val AmoledObsidian = LauncherBackdropTheme(
        id = "amoled_obsidian",
        name = "AMOLED Obsidian",
        topColor = Color(0xFF09090B),
        middleColor = Color(0xFF121217),
        bottomColor = Color(0xFF000000),
        accentColor = Color(0xFFA78BFA),
        cardSurfaceColor = Color(0xFF16161D)
    )

    val all: List<LauncherBackdropTheme> = listOf(
        MidnightAurora,
        DeepOcean,
        EmberHorizon,
        AmoledObsidian
    )

    fun byId(id: String): LauncherBackdropTheme =
        all.firstOrNull { it.id == id } ?: MidnightAurora
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun LuminaTvTheme(
    backdropTheme: LauncherBackdropTheme = LauncherThemes.MidnightAurora,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = backdropTheme.accentColor,
        onPrimary = Color(0xFF06101C),
        secondary = backdropTheme.accentColor.copy(alpha = 0.8f),
        background = backdropTheme.bottomColor,
        onBackground = Color(0xFFF8FAFC),
        surface = backdropTheme.cardSurfaceColor,
        onSurface = Color(0xFFF8FAFC),
        surfaceVariant = Color(0xFF1E293B),
        onSurfaceVariant = Color(0xFFCBD5E1)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
