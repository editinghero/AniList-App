package com.example.web

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object AppIconManager {

    private const val ALIAS_PACKAGE = "com.example"
    private const val DEFAULT_ALIAS = "LauncherDefault"

    private val themeToAlias: Map<String, String> = mapOf(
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

    private val allAliases: List<String> = themeToAlias.values.distinct()

    @Volatile
    private var pendingThemeId: String? = null

    fun queueThemeIcon(themeId: String) {
        pendingThemeId = themeId
    }

    fun applyPendingIconIfNeeded(context: Context) {
        val desiredTheme = pendingThemeId ?: return
        val targetAlias = themeToAlias[desiredTheme] ?: DEFAULT_ALIAS
        val pm = context.packageManager
        val pkg = context.packageName

        val targetComponent = ComponentName(pkg, "$ALIAS_PACKAGE.$targetAlias")
        val targetActive = isAliasActive(pm, targetComponent, targetAlias == DEFAULT_ALIAS)

        val activeOthers = allAliases.filter { alias ->
            if (alias == targetAlias) return@filter false
            val comp = ComponentName(pkg, "$ALIAS_PACKAGE.$alias")
            isAliasActive(pm, comp, alias == DEFAULT_ALIAS)
        }

        if (targetActive && activeOthers.isEmpty()) {
            return
        }

        runCatching {
            if (!targetActive) {
                pm.setComponentEnabledSetting(
                    targetComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
            for (alias in activeOthers) {
                val comp = ComponentName(pkg, "$ALIAS_PACKAGE.$alias")
                pm.setComponentEnabledSetting(
                    comp,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }

    private fun isAliasActive(
        pm: PackageManager,
        component: ComponentName,
        isDefault: Boolean,
    ): Boolean {
        val state = runCatching { pm.getComponentEnabledSetting(component) }
            .getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
            (isDefault && state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
    }
}
