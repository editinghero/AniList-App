package com.anilist.wrapper.web

import android.app.Application
import android.net.Uri
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AniTab {
    HOME,
    ANIME,
    MANGA,
    SEARCH,
    NOTIFICATION,
    FORUM,
}

sealed interface AniListPageState {
    data object InitialLoading : AniListPageState
    data object Loaded : AniListPageState
    data class Error(
        val isOffline: Boolean,
        val failingUrl: String,
    ) : AniListPageState
}

data class AniListUiState(
    val syncedTheme: SyncedAniListTheme = SyncedAniListTheme(),
    val pageState: AniListPageState = AniListPageState.InitialLoading,
    val loadProgress: Int = 0,
    val canPullToRefresh: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOnline: Boolean = true,
    val currentUrl: String = AniListSiteConfig.HOME_URL,
    val activeTab: AniTab? = AniTab.HOME,
    val showTopBar: Boolean = true,
    val isTopBarScrollVisible: Boolean = true,
    val isSignedIn: Boolean = false,
    val isLandingPage: Boolean = false,
    val username: String = "",
    val avatarUrl: String = "",
    val unreadNotifications: Int = 0,
    val swapForumNotification: Boolean = false,
    val autoHideNavbar: Boolean = false,
) {
    val isTopBarShown: Boolean
        get() = showTopBar && isTopBarScrollVisible

    val isBottomBarShown: Boolean
        get() = !autoHideNavbar || isTopBarScrollVisible
}

class AniListWebViewModel(application: Application) : AndroidViewModel(application) {
    private val themeStore = ThemeSyncStore(application)
    private val connectivityMonitor = ConnectivityMonitor(application)

    private val _uiState = MutableStateFlow(
        AniListUiState(isOnline = connectivityMonitor.checkCurrentlyOnline()),
    )
    val uiState: StateFlow<AniListUiState> = _uiState.asStateFlow()

    private val _autoReloadEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val autoReloadEvents: SharedFlow<Unit> = _autoReloadEvents.asSharedFlow()

    private val bootStartTimeMs = SystemClock.elapsedRealtime()
    private var pendingLoadedReveal = false
    private var hydratedTheme = false
    private var hydratedSwap = false
    private var hydratedAutoHide = false
    private var pendingNavPath: String? = null
    private var pendingNavAtMs: Long = 0L

    init {
        connectivityMonitor.start()

        viewModelScope.launch {
            themeStore.syncedThemeFlow.collect { savedTheme ->
                if (!hydratedTheme) {
                    hydratedTheme = true
                    AppIconManager.queueThemeIcon(savedTheme.customThemeId)
                    _uiState.update { it.copy(syncedTheme = savedTheme) }
                }
            }
        }

        viewModelScope.launch {
            themeStore.swapForumNotificationFlow.collect { swapped ->
                if (!hydratedSwap) {
                    hydratedSwap = true
                    _uiState.update { it.copy(swapForumNotification = swapped) }
                }
            }
        }

        viewModelScope.launch {
            themeStore.autoHideNavbarFlow.collect { enabled ->
                if (!hydratedAutoHide) {
                    hydratedAutoHide = true
                    _uiState.update { it.copy(autoHideNavbar = enabled) }
                }
            }
        }

        viewModelScope.launch {
            connectivityMonitor.isOnline.collect { online ->
                val wasError = _uiState.value.pageState is AniListPageState.Error
                _uiState.update { it.copy(isOnline = online) }
                if (online && wasError) {
                    _autoReloadEvents.tryEmit(Unit)
                }
            }
        }

        viewModelScope.launch {
            connectivityMonitor.isOnline.drop(1).collect { online ->
                if (!online && _uiState.value.pageState is AniListPageState.InitialLoading) {
                    _uiState.update {
                        it.copy(
                            pageState = AniListPageState.Error(
                                isOffline = true,
                                failingUrl = it.currentUrl,
                            ),
                            isRefreshing = false,
                        )
                    }
                }
            }
        }
    }

    fun targetPathForTab(tab: AniTab): String {
        val state = _uiState.value
        val user = state.username.trim()
        val encodedUser = if (user.isNotEmpty()) Uri.encode(user) else ""
        return when (tab) {
            AniTab.HOME -> if (state.isSignedIn || encodedUser.isNotEmpty()) "/home" else "/"
            AniTab.ANIME -> if (encodedUser.isNotEmpty()) "/user/$encodedUser/animelist" else "/search/anime/trending"
            AniTab.MANGA -> if (encodedUser.isNotEmpty()) "/user/$encodedUser/mangalist" else "/search/manga/trending"
            AniTab.SEARCH -> "/search/anime"
            AniTab.NOTIFICATION -> "/notifications"
            AniTab.FORUM -> "/forum/overview"
        }
    }

    fun targetPathForForum(): String = "/forum/overview"

    fun targetPathForNotifications(): String = "/notifications"

    fun targetPathForProfile(): String {
        val user = _uiState.value.username.trim()
        return if (user.isNotEmpty()) "/user/${Uri.encode(user)}" else "/login"
    }

    fun targetPathForSettings(): String {
        val user = _uiState.value.username.trim()
        return if (user.isNotEmpty()) "/settings" else "/login"
    }

    fun targetPathForSignIn(): String = "/login"

    fun onTabSelectedOptimistic(tab: AniTab) {
        pendingNavPath = cleanPath(targetPathForTab(tab))
        pendingNavAtMs = SystemClock.elapsedRealtime()
        _uiState.update { state ->
            state.copy(
                activeTab = tab,
                showTopBar = tab == AniTab.HOME,
                isTopBarScrollVisible = true,
            )
        }
    }

    fun onHeaderDestinationSelected(targetPath: String? = null) {
        pendingNavPath = targetPath?.let { cleanPath(it) }
        pendingNavAtMs = SystemClock.elapsedRealtime()
        _uiState.update {
            it.copy(
                activeTab = null,
                showTopBar = false,
                isTopBarScrollVisible = true,
            )
        }
    }

    fun onTopBarScrollChanged(visible: Boolean) {
        _uiState.update { state ->
            if (state.isTopBarScrollVisible == visible) state else state.copy(isTopBarScrollVisible = visible)
        }
    }

    fun onCustomThemeSelected(themeId: String) {
        val preset = SyncedAniListTheme.forCustomTheme(themeId)
        val updated = preset ?: SyncedAniListTheme(
            backgroundArgb = SyncedAniListTheme.DEFAULT_BG_ARGB,
            surfaceArgb = SyncedAniListTheme.DEFAULT_SURFACE_ARGB,
            primaryArgb = SyncedAniListTheme.DEFAULT_PRIMARY_ARGB,
            glassArgb = SyncedAniListTheme.DEFAULT_GLASS_DARK_ARGB,
            isDark = true,
            customThemeId = CustomThemeId.NONE,
        )
        AppIconManager.queueThemeIcon(updated.customThemeId)
        _uiState.update { it.copy(syncedTheme = updated) }
        viewModelScope.launch {
            themeStore.save(updated)
        }
    }

    fun onSwapForumNotificationChanged(swapped: Boolean) {
        _uiState.update { it.copy(swapForumNotification = swapped) }
        viewModelScope.launch {
            themeStore.saveSwapForumNotification(swapped)
        }
    }

    fun onAutoHideNavbarChanged(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                autoHideNavbar = enabled,
                isTopBarScrollVisible = true,
            )
        }
        viewModelScope.launch {
            themeStore.saveAutoHideNavbar(enabled)
        }
    }

    fun onThemeSynced(bgHex: String?, surfaceHex: String?, primaryHex: String?, isDark: Boolean) {
        val current = _uiState.value.syncedTheme
        if (current.customThemeId != CustomThemeId.NONE) return
        val updated = SyncedAniListTheme(
            backgroundArgb = ThemeSyncStore.parseHexOrDefault(bgHex, current.backgroundArgb),
            surfaceArgb = ThemeSyncStore.parseHexOrDefault(surfaceHex, current.surfaceArgb),
            primaryArgb = ThemeSyncStore.parseHexOrDefault(primaryHex, current.primaryArgb),
            glassArgb = if (isDark) {
                SyncedAniListTheme.DEFAULT_GLASS_DARK_ARGB
            } else {
                SyncedAniListTheme.DEFAULT_GLASS_LIGHT_ARGB
            },
            isDark = isDark,
            customThemeId = CustomThemeId.NONE,
        )
        if (updated != current) {
            _uiState.update { it.copy(syncedTheme = updated) }
            viewModelScope.launch {
                themeStore.save(updated)
            }
        }
    }

    fun onRouteChanged(url: String?) {
        if (url.isNullOrBlank() || !url.startsWith("http")) return
        val path = cleanPath(url)
        val pending = pendingNavPath
        if (pending != null) {
            val elapsed = SystemClock.elapsedRealtime() - pendingNavAtMs
            val reachedTarget = path == pending || (pending.isNotEmpty() && path.startsWith("$pending/"))
            val pendingIsHome = pending.isEmpty() || pending == "/home"
            val pathIsHome = path.isEmpty() || path == "/home"
            if (reachedTarget || elapsed > 2500L) {
                pendingNavPath = null
            } else if (pendingIsHome != pathIsHome) {
                return
            } else if (path != cleanPath(_uiState.value.currentUrl)) {
                pendingNavPath = null
            }
        }
        val resolvedTab = resolveTab(path)
        val isHomeOrLanding = resolvedTab == AniTab.HOME
        _uiState.update { state ->
            val inferredLanding = !state.isSignedIn && path.isEmpty()
            val pathChanged = cleanPath(state.currentUrl) != path
            state.copy(
                currentUrl = url,
                activeTab = resolvedTab,
                showTopBar = isHomeOrLanding,
                isTopBarScrollVisible = if (pathChanged) true else state.isTopBarScrollVisible,
                isLandingPage = inferredLanding,
            )
        }
    }

    fun onUserStateChanged(
        username: String,
        avatarUrl: String,
        unreadCount: Int,
        isSignedIn: Boolean,
        isLandingPage: Boolean,
    ) {
        _uiState.update { state ->
            state.copy(
                username = if (isSignedIn) username.ifBlank { state.username } else "",
                avatarUrl = if (isSignedIn) avatarUrl.ifBlank { state.avatarUrl } else "",
                unreadNotifications = if (isSignedIn) unreadCount else 0,
                isSignedIn = isSignedIn,
                isLandingPage = isLandingPage,
            )
        }
    }

    fun onProgressChanged(progress: Int) {
        val clamped = progress.coerceIn(0, 100)
        _uiState.update { if (it.loadProgress == clamped) it else it.copy(loadProgress = clamped) }
        if (clamped >= 70 && _uiState.value.pageState is AniListPageState.InitialLoading) {
            scheduleRevealAfterMinSplash()
        }
    }

    fun onPageStarted(url: String?) {
        if (!url.isNullOrBlank() && url.startsWith("http")) {
            onRouteChanged(url)
        }
        _uiState.update { state ->
            state.copy(
                loadProgress = if (state.loadProgress == 0) 10 else state.loadProgress,
            )
        }
    }

    fun onPageVisibleOrFinished(url: String?) {
        if (!url.isNullOrBlank() && url.startsWith("http")) {
            onRouteChanged(url)
        }
        val keepError = _uiState.value.pageState is AniListPageState.Error && !connectivityMonitor.checkCurrentlyOnline()
        val wasBooting = _uiState.value.pageState is AniListPageState.InitialLoading
        _uiState.update { state ->
            state.copy(
                pageState = if (keepError || wasBooting) state.pageState else AniListPageState.Loaded,
                loadProgress = 100,
                isRefreshing = false,
            )
        }
        if (wasBooting && !keepError) {
            scheduleRevealAfterMinSplash()
        }
    }

    private fun scheduleRevealAfterMinSplash() {
        if (pendingLoadedReveal) return
        pendingLoadedReveal = true
        val elapsed = SystemClock.elapsedRealtime() - bootStartTimeMs
        val remainingMs = (240L - elapsed).coerceAtLeast(0L)
        viewModelScope.launch {
            if (remainingMs > 0L) {
                delay(remainingMs)
            }
            _uiState.update { state ->
                if (state.pageState is AniListPageState.InitialLoading) {
                    state.copy(pageState = AniListPageState.Loaded)
                } else {
                    state
                }
            }
        }
    }

    fun onMainFrameError(failingUrl: String?) {
        val online = connectivityMonitor.checkCurrentlyOnline()
        _uiState.update { state ->
            state.copy(
                pageState = AniListPageState.Error(
                    isOffline = !online,
                    failingUrl = failingUrl ?: state.currentUrl,
                ),
                isRefreshing = false,
                loadProgress = 0,
            )
        }
    }

    fun onPullToRefreshGateChanged(canPull: Boolean) {
        _uiState.update { if (it.canPullToRefresh == canPull) it else it.copy(canPullToRefresh = canPull) }
    }

    fun onRefreshTriggered() {
        _uiState.update { state ->
            state.copy(
                isRefreshing = true,
                pageState = if (state.pageState is AniListPageState.Error) {
                    AniListPageState.InitialLoading
                } else {
                    state.pageState
                },
            )
        }
    }

    fun onRetryClicked() {
        pendingLoadedReveal = false
        _uiState.update { state ->
            state.copy(
                pageState = AniListPageState.InitialLoading,
                loadProgress = 12,
                isRefreshing = false,
            )
        }
    }

    private fun cleanPath(url: String): String =
        runCatching { Uri.parse(url).path?.lowercase().orEmpty() }
            .getOrDefault("")
            .trimEnd('/')

    private fun resolveTab(clean: String): AniTab? {
        return when {
            clean.isEmpty() || clean == "/home" -> AniTab.HOME
            clean == "/notifications" || clean.startsWith("/notifications/") -> AniTab.NOTIFICATION
            clean == "/forum" || clean.startsWith("/forum/") -> AniTab.FORUM
            clean.contains("/animelist") || clean.startsWith("/anime/") || clean.startsWith("/search/anime/trending") -> AniTab.ANIME
            clean.contains("/mangalist") || clean.startsWith("/manga/") || clean.startsWith("/search/manga") -> AniTab.MANGA
            clean == "/search" || clean.startsWith("/search/") -> AniTab.SEARCH
            else -> null
        }
    }

    override fun onCleared() {
        connectivityMonitor.stop()
        super.onCleared()
    }
}
