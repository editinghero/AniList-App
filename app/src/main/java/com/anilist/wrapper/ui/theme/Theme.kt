package com.anilist.wrapper.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.anilist.wrapper.web.SyncedAniListTheme

@Composable
fun AniListTheme(
    syncedTheme: SyncedAniListTheme,
    content: @Composable () -> Unit,
) {
    val bg = Color(syncedTheme.backgroundArgb)
    val surface = Color(syncedTheme.surfaceArgb)
    val primary = Color(syncedTheme.primaryArgb)

    val colorScheme = if (syncedTheme.isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = AniListBootNavy,
            background = bg,
            onBackground = AniListWhite,
            surface = surface,
            onSurface = AniListWhite,
            surfaceVariant = surface,
            onSurfaceVariant = AniListSoftTextDark,
            outline = GlassBorderDark,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = AniListWhite,
            background = bg,
            onBackground = AniListInkLight,
            surface = surface,
            onSurface = AniListInkLight,
            surfaceVariant = surface,
            onSurfaceVariant = AniListSoftTextLight,
            outline = GlassBorderLight,
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}
