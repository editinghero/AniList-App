package com.anilist.wrapper.web

import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aniListThemeDataStore by preferencesDataStore(name = "anilist_shell_theme")

object CustomThemeId {
    const val NONE = "none"
    const val AMOLED = "amoled"
    const val CATPPUCCIN = "catppuccin"
    const val ESPRESSO = "espresso"
    const val VICE = "vice"
    const val NOIR = "noir"
    const val VELVET = "velvet"
    const val UMI = "umi"
    const val CYBER = "cybermatcha"
    const val MONO = "mono"
    const val KINTSUGI = "kintsugi"
    const val GLACIER = "glacier"
    const val CRIMSON = "crimson"
    const val STICKY = "sticky"
    const val PAPER = "paper"
    const val MATCHA = "matcha"
    const val MOMIJI = "momiji"
    const val SAKURA = "sakura"
    const val BARA = "bara"
    const val HAZE = "haze"
    const val SNAX_BOX = "pastel"
}

data class SyncedAniListTheme(
    val backgroundArgb: Int = DEFAULT_BG_ARGB,
    val surfaceArgb: Int = DEFAULT_SURFACE_ARGB,
    val primaryArgb: Int = DEFAULT_PRIMARY_ARGB,
    val glassArgb: Int = DEFAULT_GLASS_DARK_ARGB,
    val isDark: Boolean = true,
    val customThemeId: String = CustomThemeId.NONE,
) {
    companion object {
        const val DEFAULT_BG_ARGB: Int = 0xFF0B1622.toInt()
        const val DEFAULT_SURFACE_ARGB: Int = 0xFF151F2E.toInt()
        const val DEFAULT_PRIMARY_ARGB: Int = 0xFF02A9FF.toInt()
        const val DEFAULT_GLASS_DARK_ARGB: Int = 0x8E10151D.toInt()
        const val DEFAULT_GLASS_LIGHT_ARGB: Int = 0xA6F5F7FA.toInt()

        fun forCustomTheme(themeId: String): SyncedAniListTheme? = when (themeId) {
            CustomThemeId.AMOLED -> SyncedAniListTheme(
                backgroundArgb = 0xFF000000.toInt(),
                surfaceArgb = 0xFF0B0B0F.toInt(),
                primaryArgb = 0xFF02A9FF.toInt(),
                glassArgb = 0x99060608.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.AMOLED,
            )
            CustomThemeId.CATPPUCCIN, "budou" -> SyncedAniListTheme(
                backgroundArgb = 0xFF14111A.toInt(),
                surfaceArgb = 0xFF1F1A27.toInt(),
                primaryArgb = 0xFFC19FE9.toInt(),
                glassArgb = 0x9917131E.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.CATPPUCCIN,
            )
            CustomThemeId.ESPRESSO -> SyncedAniListTheme(
                backgroundArgb = 0xFF13100E.toInt(),
                surfaceArgb = 0xFF1C1714.toInt(),
                primaryArgb = 0xFFE58553.toInt(),
                glassArgb = 0x9916120F.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.ESPRESSO,
            )
            CustomThemeId.VICE -> SyncedAniListTheme(
                backgroundArgb = 0xFF1C1C34.toInt(),
                surfaceArgb = 0xFF29294A.toInt(),
                primaryArgb = 0xFFFFB2C6.toInt(),
                glassArgb = 0x991E1E38.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.VICE,
            )
            CustomThemeId.NOIR -> SyncedAniListTheme(
                backgroundArgb = 0xFF0D0D0D.toInt(),
                surfaceArgb = 0xFF151515.toInt(),
                primaryArgb = 0xFFFF507C.toInt(),
                glassArgb = 0x990E0C0D.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.NOIR,
            )
            CustomThemeId.VELVET -> SyncedAniListTheme(
                backgroundArgb = 0xFF212121.toInt(),
                surfaceArgb = 0xFF262626.toInt(),
                primaryArgb = 0xFFFFC17B.toInt(),
                glassArgb = 0x99222024.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.VELVET,
            )
            CustomThemeId.UMI -> SyncedAniListTheme(
                backgroundArgb = 0xFF191213.toInt(),
                surfaceArgb = 0xFF22191A.toInt(),
                primaryArgb = 0xFFD66879.toInt(),
                glassArgb = 0x991C1416.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.UMI,
            )
            CustomThemeId.CYBER -> SyncedAniListTheme(
                backgroundArgb = 0xFF0B0E0C.toInt(),
                surfaceArgb = 0xFF131916.toInt(),
                primaryArgb = 0xFF3DE689.toInt(),
                glassArgb = 0x990D120F.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.CYBER,
            )
            CustomThemeId.MONO -> SyncedAniListTheme(
                backgroundArgb = 0xFF101010.toInt(),
                surfaceArgb = 0xFF1A1A1A.toInt(),
                primaryArgb = 0xFFEEEEEE.toInt(),
                glassArgb = 0x99131313.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.MONO,
            )
            CustomThemeId.KINTSUGI, "midnight" -> SyncedAniListTheme(
                backgroundArgb = 0xFF141414.toInt(),
                surfaceArgb = 0xFF1E1E1E.toInt(),
                primaryArgb = 0xFFDFC69B.toInt(),
                glassArgb = 0x99161616.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.KINTSUGI,
            )
            CustomThemeId.GLACIER -> SyncedAniListTheme(
                backgroundArgb = 0xFF0F141B.toInt(),
                surfaceArgb = 0xFF171F29.toInt(),
                primaryArgb = 0xFF7DD3E8.toInt(),
                glassArgb = 0x99111821.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.GLACIER,
            )
            CustomThemeId.CRIMSON -> SyncedAniListTheme(
                backgroundArgb = 0xFF120D0F.toInt(),
                surfaceArgb = 0xFF1C1417.toInt(),
                primaryArgb = 0xFFF05454.toInt(),
                glassArgb = 0x99150E11.toInt(),
                isDark = true,
                customThemeId = CustomThemeId.CRIMSON,
            )
            CustomThemeId.STICKY -> SyncedAniListTheme(
                backgroundArgb = 0xFFFBF7EC.toInt(),
                surfaceArgb = 0xFFFFFFFF.toInt(),
                primaryArgb = 0xFF9E3B42.toInt(),
                glassArgb = 0xC4FBF7EC.toInt(),
                isDark = false,
                customThemeId = CustomThemeId.STICKY,
            )
            CustomThemeId.PAPER -> SyncedAniListTheme(
                backgroundArgb = 0xFFF8F4E8.toInt(),
                surfaceArgb = 0xFFFDFBF5.toInt(),
                primaryArgb = 0xFF2B6E6E.toInt(),
                glassArgb = 0xC4F8F4E8.toInt(),
                isDark = false,
                customThemeId = CustomThemeId.PAPER,
            )
            CustomThemeId.MATCHA -> SyncedAniListTheme(
                backgroundArgb = 0xFFEEF7EC.toInt(),
                surfaceArgb = 0xFFF7FCF6.toInt(),
                primaryArgb = 0xFF29633F.toInt(),
                glassArgb = 0xC4EEF7EC.toInt(),
                isDark = false,
                customThemeId = CustomThemeId.MATCHA,
            )
            CustomThemeId.MOMIJI -> SyncedAniListTheme(
                backgroundArgb = 0xFFFDEEE1.toInt(),
                surfaceArgb = 0xFFFFF9F2.toInt(),
                primaryArgb = 0xFF994D22.toInt(),
                glassArgb = 0xC4FDEEE1.toInt(),
                isDark = false,
                customThemeId = CustomThemeId.MOMIJI,
            )
            CustomThemeId.SAKURA -> SyncedAniListTheme(
                backgroundArgb = 0xFFF7EFE6.toInt(),
                surfaceArgb = 0xFFFFF9F5.toInt(),
                primaryArgb = 0xFFB54557.toInt(),
                glassArgb = 0xC4FAF2EB.toInt(),
                isDark = false,
                customThemeId = CustomThemeId.SAKURA,
            )
            CustomThemeId.BARA -> SyncedAniListTheme(
                backgroundArgb = 0xFFFCEEEC.toInt(),
                surfaceArgb = 0xFFFFF8F8.toInt(),
                primaryArgb = 0xFF8F4876.toInt(),
                glassArgb = 0xC4FCEEEC.toInt(),
                isDark = false,
                customThemeId = CustomThemeId.BARA,
            )
            CustomThemeId.HAZE -> SyncedAniListTheme(
                backgroundArgb = 0xFFF0E9E0.toInt(),
                surfaceArgb = 0xFFFAF6F0.toInt(),
                primaryArgb = 0xFF5B4894.toInt(),
                glassArgb = 0xC4F0E9E0.toInt(),
                isDark = false,
                customThemeId = CustomThemeId.HAZE,
            )
            CustomThemeId.SNAX_BOX -> SyncedAniListTheme(
                backgroundArgb = 0xFFFAF7F0.toInt(),
                surfaceArgb = 0xFFFFFDF9.toInt(),
                primaryArgb = 0xFF1C6350.toInt(),
                glassArgb = 0xC4FAF7F0.toInt(),
                isDark = false,
                customThemeId = CustomThemeId.SNAX_BOX,
            )
            else -> null
        }
    }
}

class ThemeSyncStore(private val context: Context) {
    private object Keys {
        val BG = intPreferencesKey("bg_argb")
        val SURFACE = intPreferencesKey("surface_argb")
        val PRIMARY = intPreferencesKey("primary_argb")
        val GLASS = intPreferencesKey("glass_argb")
        val IS_DARK = booleanPreferencesKey("is_dark")
        val CUSTOM_THEME = stringPreferencesKey("custom_theme_id")
        val SWAP_FORUM_NOTIFICATION = booleanPreferencesKey("swap_forum_notification")
        val AUTO_HIDE_NAVBAR = booleanPreferencesKey("auto_hide_navbar")
    }

    val syncedThemeFlow: Flow<SyncedAniListTheme> = context.aniListThemeDataStore.data.map { prefs ->
        val customId = prefs[Keys.CUSTOM_THEME] ?: CustomThemeId.NONE
        SyncedAniListTheme.forCustomTheme(customId) ?: SyncedAniListTheme(
            backgroundArgb = prefs[Keys.BG] ?: SyncedAniListTheme.DEFAULT_BG_ARGB,
            surfaceArgb = prefs[Keys.SURFACE] ?: SyncedAniListTheme.DEFAULT_SURFACE_ARGB,
            primaryArgb = prefs[Keys.PRIMARY] ?: SyncedAniListTheme.DEFAULT_PRIMARY_ARGB,
            glassArgb = prefs[Keys.GLASS] ?: if (prefs[Keys.IS_DARK] != false) {
                SyncedAniListTheme.DEFAULT_GLASS_DARK_ARGB
            } else {
                SyncedAniListTheme.DEFAULT_GLASS_LIGHT_ARGB
            },
            isDark = prefs[Keys.IS_DARK] ?: true,
            customThemeId = CustomThemeId.NONE,
        )
    }

    val swapForumNotificationFlow: Flow<Boolean> = context.aniListThemeDataStore.data.map { prefs ->
        prefs[Keys.SWAP_FORUM_NOTIFICATION] ?: false
    }

    val autoHideNavbarFlow: Flow<Boolean> = context.aniListThemeDataStore.data.map { prefs ->
        prefs[Keys.AUTO_HIDE_NAVBAR] ?: false
    }

    suspend fun save(theme: SyncedAniListTheme) {
        context.aniListThemeDataStore.edit { prefs ->
            prefs[Keys.BG] = theme.backgroundArgb
            prefs[Keys.SURFACE] = theme.surfaceArgb
            prefs[Keys.PRIMARY] = theme.primaryArgb
            prefs[Keys.GLASS] = theme.glassArgb
            prefs[Keys.IS_DARK] = theme.isDark
            prefs[Keys.CUSTOM_THEME] = theme.customThemeId
        }
    }

    suspend fun saveSwapForumNotification(swapped: Boolean) {
        context.aniListThemeDataStore.edit { prefs ->
            prefs[Keys.SWAP_FORUM_NOTIFICATION] = swapped
        }
    }

    suspend fun saveAutoHideNavbar(enabled: Boolean) {
        context.aniListThemeDataStore.edit { prefs ->
            prefs[Keys.AUTO_HIDE_NAVBAR] = enabled
        }
    }

    companion object {
        fun parseHexOrDefault(hex: String?, fallback: Int): Int {
            if (hex.isNullOrBlank()) return fallback
            return runCatching { AndroidColor.parseColor(hex.trim()) }.getOrDefault(fallback)
        }
    }
}
