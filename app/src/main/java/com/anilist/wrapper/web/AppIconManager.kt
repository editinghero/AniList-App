package com.anilist.wrapper.web

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object AppIconManager {
    private const val DEFAULT_ALIAS = "LauncherDefault"

    private val themeToAlias = mapOf(
        CustomThemeId.NONE to DEFAULT_ALIAS,
        CustomThemeId.AMOLED to "LauncherAmoled",
        CustomThemeId.CATPPUCCIN to "LauncherCatppuccin",
        CustomThemeId.ESPRESSO to "LauncherEspresso",
        CustomThemeId.VICE to "LauncherVice",
        CustomThemeId.NOIR to "LauncherNoir",
        CustomThemeId.VELVET to "LauncherVelvet",
        "budou" to "LauncherCatppuccin",
        CustomThemeId.UMI to "LauncherUmi",
        CustomThemeId.CYBER to "LauncherCyber",
        CustomThemeId.MONO to "LauncherMono",
        CustomThemeId.KINTSUGI to "LauncherKintsugi",
        "midnight" to "LauncherKintsugi",
        CustomThemeId.GLACIER to "LauncherGlacier",
        CustomThemeId.CRIMSON to "LauncherCrimson",
        CustomThemeId.STICKY to "LauncherSticky",
        CustomThemeId.PAPER to "LauncherPaper",
        CustomThemeId.MATCHA to "LauncherMatcha",
        CustomThemeId.MOMIJI to "LauncherMomiji",
        CustomThemeId.SAKURA to "LauncherSakura",
        CustomThemeId.BARA to "LauncherBara",
        CustomThemeId.HAZE to "LauncherHaze",
        CustomThemeId.SNAX_BOX to "LauncherPastel",
    )

    private val allAliases = themeToAlias.values.distinct()

    @Volatile
    private var pendingThemeId: String? = null

    fun queueThemeIcon(themeId: String) {
        pendingThemeId = themeId
    }

    fun applyPendingIconIfNeeded(context: Context) {
        val desired = pendingThemeId ?: return
        val targetAlias = themeToAlias[desired] ?: DEFAULT_ALIAS
        val pm = context.packageManager
        val pkg = context.packageName
        val target = ComponentName(pkg, "$pkg.$targetAlias")
        val targetActive = isAliasActive(pm, target, targetAlias == DEFAULT_ALIAS)
        val activeOthers = allAliases.filter { alias ->
            alias != targetAlias && isAliasActive(pm, ComponentName(pkg, "$pkg.$alias"), alias == DEFAULT_ALIAS)
        }
        if (targetActive && activeOthers.isEmpty()) return

        runCatching {
            if (!targetActive) {
                pm.setComponentEnabledSetting(
                    target,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
            for (alias in activeOthers) {
                pm.setComponentEnabledSetting(
                    ComponentName(pkg, "$pkg.$alias"),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }

    private fun isAliasActive(pm: PackageManager, component: ComponentName, isDefault: Boolean): Boolean {
        val state = runCatching { pm.getComponentEnabledSetting(component) }
            .getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
            (isDefault && state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
    }
}
