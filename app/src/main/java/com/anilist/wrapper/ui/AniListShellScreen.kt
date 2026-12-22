package com.anilist.wrapper.ui

import android.content.Context
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.anilist.wrapper.R
import com.anilist.wrapper.ui.theme.AniListBootBlack
import com.anilist.wrapper.web.AniListPageState
import com.anilist.wrapper.web.AniListUiState
import com.anilist.wrapper.web.AniTab
import com.anilist.wrapper.web.BlurPillRect
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun AniListShellScreen(
    uiState: AniListUiState,
    webViewProvider: () -> WebView,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
    onSelectTab: (AniTab) -> Unit,
    onBrandClick: () -> Unit,
    onTopForumOrNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSignInClick: () -> Unit,
    onInsetsChanged: (
        statusDp: Int,
        navDp: Int,
        topBarDp: Int,
        bottomBarDp: Int,
        topBarVisible: Boolean,
        bottomBarVisible: Boolean,
        hasTopSpace: Boolean,
        isLanding: Boolean,
    ) -> Unit,
    onBlurPillRectChanged: (which: String, rect: BlurPillRect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestCanPull = rememberUpdatedState(uiState.canPullToRefresh)
    val isBooting = uiState.pageState is AniListPageState.InitialLoading
    val accentColor = Color(uiState.syncedTheme.primaryArgb)
    val glassColor = Color(uiState.syncedTheme.glassArgb)
    val bgColor = if (isBooting) AniListBootBlack else Color(uiState.syncedTheme.backgroundArgb)
    val topBarAllowedNow = !isBooting && uiState.showTopBar && uiState.pageState !is AniListPageState.Error
    val showTopPillNow = topBarAllowedNow && uiState.isTopBarScrollVisible
    val showBottomPillNow = !isBooting && uiState.isBottomBarShown && uiState.pageState !is AniListPageState.Error

    val density = LocalDensity.current
    val statusTopPx = WindowInsets.statusBars.getTop(density)
    val navBottomPx = WindowInsets.navigationBars.getBottom(density)
    val statusDp = with(density) { statusTopPx.toDp().value }.roundToInt()
    val navDp = with(density) { navBottomPx.toDp().value }.roundToInt()
    val topBarTotalDp = statusDp + 52
    val bottomBarTotalDp = navDp + 88

    var topPillRect by remember { mutableStateOf(BlurPillRect()) }
    var bottomPillRect by remember { mutableStateOf(BlurPillRect()) }

    val refreshStartPx = with(density) {
        (if (uiState.showTopBar) topBarTotalDp + 4 else statusDp + 12).dp.roundToPx()
    }
    val refreshEndPx = with(density) {
        ((if (uiState.showTopBar) topBarTotalDp + 4 else statusDp + 12) + 56).dp.roundToPx()
    }

    LaunchedEffect(
        statusDp,
        navDp,
        topBarTotalDp,
        bottomBarTotalDp,
        showTopPillNow,
        showBottomPillNow,
        topBarAllowedNow,
        uiState.isLandingPage,
    ) {
        onInsetsChanged(
            statusDp,
            navDp,
            topBarTotalDp,
            bottomBarTotalDp,
            showTopPillNow,
            showBottomPillNow,
            topBarAllowedNow,
            uiState.isLandingPage,
        )
    }

    LaunchedEffect(topPillRect, showTopPillNow) {
        onBlurPillRectChanged("top", topPillRect.copy(visible = showTopPillNow && topPillRect.widthDp > 0f))
    }

    LaunchedEffect(bottomPillRect, showBottomPillNow) {
        onBlurPillRectChanged("bottom", bottomPillRect.copy(visible = showBottomPillNow && bottomPillRect.widthDp > 0f))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .testTag("anilist_webview_container"),
            factory = { context ->
                val webView = webViewProvider()
                (webView.parent as? ViewGroup)?.removeView(webView)

                SmartRefreshLayout(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    applyAppearance(
                        bg = uiState.syncedTheme.backgroundArgb,
                        surface = uiState.syncedTheme.surfaceArgb,
                        primary = uiState.syncedTheme.primaryArgb,
                        startPx = refreshStartPx,
                        endPx = refreshEndPx,
                    )
                    setOnChildScrollUpCallback { _, _ ->
                        !latestCanPull.value || webView.scrollY > 0
                    }
                    setOnRefreshListener { onRefresh() }
                    addView(webView)
                }
            },
            update = { swipeLayout ->
                swipeLayout.applyAppearance(
                    bg = uiState.syncedTheme.backgroundArgb,
                    surface = uiState.syncedTheme.surfaceArgb,
                    primary = uiState.syncedTheme.primaryArgb,
                    startPx = refreshStartPx,
                    endPx = refreshEndPx,
                )
                if (swipeLayout.isRefreshing != uiState.isRefreshing) {
                    swipeLayout.isRefreshing = uiState.isRefreshing
                }
                val shouldEnable = uiState.pageState !is AniListPageState.Error
                if (swipeLayout.isEnabled != shouldEnable) {
                    swipeLayout.isEnabled = shouldEnable
                }
            },
        )

        if (uiState.pageState is AniListPageState.Loaded && uiState.loadProgress in 1..99 && !uiState.isRefreshing) {
            LinearProgressIndicator(
                progress = { uiState.loadProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(2.dp)
                    .align(Alignment.TopCenter)
                    .testTag("page_load_progress"),
                color = accentColor,
                trackColor = Color.Transparent,
            )
        }

        AnimatedVisibility(
            visible = showTopPillNow,
            enter = fadeIn(animationSpec = tween(140)) + slideInVertically(
                animationSpec = tween(160),
                initialOffsetY = { -it },
            ),
            exit = fadeOut(animationSpec = tween(100)) + slideOutVertically(
                animationSpec = tween(160),
                targetOffsetY = { -it },
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 6.dp),
        ) {
            var latestMeasuredTop by remember { mutableStateOf(BlurPillRect()) }
            val topSettled = transition.currentState == EnterExitState.Visible &&
                transition.targetState == EnterExitState.Visible
            LaunchedEffect(topSettled, latestMeasuredTop) {
                if (topSettled && latestMeasuredTop.widthDp > 0f) {
                    topPillRect = latestMeasuredTop
                }
            }
            FloatingAniListTopBar(
                isDark = uiState.syncedTheme.isDark,
                accentColor = accentColor,
                glassColor = glassColor,
                isLandingPage = uiState.isLandingPage,
                swapForumNotification = uiState.swapForumNotification,
                unreadNotifications = uiState.unreadNotifications,
                avatarUrl = uiState.avatarUrl,
                onBrandClick = onBrandClick,
                onForumOrNotificationClick = onTopForumOrNotificationClick,
                onProfileClick = onProfileClick,
                onSettingsClick = onSettingsClick,
                onSignInClick = onSignInClick,
                onPillBoundsChanged = { rect ->
                    latestMeasuredTop = rect
                    if (topSettled) {
                        topPillRect = rect
                    }
                },
            )
        }

        AnimatedVisibility(
            visible = showBottomPillNow,
            enter = fadeIn(animationSpec = tween(140)) + slideInVertically(
                animationSpec = tween(160),
                initialOffsetY = { it },
            ),
            exit = fadeOut(animationSpec = tween(100)) + slideOutVertically(
                animationSpec = tween(160),
                targetOffsetY = { it },
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
        ) {
            var latestMeasuredBottom by remember { mutableStateOf(BlurPillRect()) }
            val bottomSettled = transition.currentState == EnterExitState.Visible &&
                transition.targetState == EnterExitState.Visible
            LaunchedEffect(bottomSettled, latestMeasuredBottom) {
                if (bottomSettled && latestMeasuredBottom.widthDp > 0f) {
                    bottomPillRect = latestMeasuredBottom
                }
            }
            FloatingAniListBottomBar(
                isDark = uiState.syncedTheme.isDark,
                accentColor = accentColor,
                glassColor = glassColor,
                swapForumNotification = uiState.swapForumNotification,
                activeTab = uiState.activeTab,
                unreadNotifications = uiState.unreadNotifications,
                onSelectTab = onSelectTab,
                onPillBoundsChanged = { rect ->
                    latestMeasuredBottom = rect
                    if (bottomSettled) {
                        bottomPillRect = rect
                    }
                },
            )
        }

        AnimatedVisibility(
            visible = isBooting,
            enter = fadeIn(animationSpec = tween(durationMillis = 150)),
            exit = fadeOut(animationSpec = tween(durationMillis = 450)),
        ) {
            AniListBootOverlay(accentColor = accentColor)
        }

        val errorState = uiState.pageState as? AniListPageState.Error
        AnimatedVisibility(
            visible = errorState != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            if (errorState != null) {
                AniListOfflineScreen(
                    isOffline = errorState.isOffline,
                    onRetry = onRetry,
                    onOpenInBrowser = { onOpenInBrowser(errorState.failingUrl) },
                )
            }
        }
    }
}

@Composable
private fun AniListBootOverlay(accentColor: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "anilist_splash")

    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(durationMillis = 260),
        label = "splash_accent",
    )

    val shineProgress by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "splash_shine",
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "splash_hairline_pulse",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AniListBootBlack)
            .testTag("anilist_boot_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        val bandWidth = size.width * 0.28f
                        val centerX = size.width * shineProgress
                        val shineBrush = Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.45f to Color.White.copy(alpha = 0.68f),
                                0.55f to Color.White.copy(alpha = 0.68f),
                                1.0f to Color.Transparent,
                            ),
                            start = Offset(centerX - bandWidth, 0f),
                            end = Offset(centerX + bandWidth, size.height * 0.18f),
                        )
                        drawRect(
                            brush = shineBrush,
                            blendMode = BlendMode.SrcAtop,
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_anilist_logo_l),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(animatedAccent),
                    modifier = Modifier.fillMaxSize(),
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_anilist_logo_a),
                    contentDescription = stringResource(R.string.app_name),
                    colorFilter = ColorFilter.tint(Color(0xFFFEFEFE)),
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(1.dp)
                    .background(Color.White.copy(alpha = pulseAlpha)),
            )
        }
    }
}

@Composable
private fun AniListOfflineScreen(
    isOffline: Boolean,
    onRetry: () -> Unit,
    onOpenInBrowser: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
            .testTag("anilist_offline_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 320.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isOffline) Icons.Rounded.WifiOff else Icons.Rounded.CloudOff,
                    contentDescription = stringResource(R.string.cd_offline_icon),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(if (isOffline) R.string.offline_title else R.string.error_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(if (isOffline) R.string.offline_subtitle else R.string.error_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("retry_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_retry_icon),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_retry),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onOpenInBrowser,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("open_browser_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_open_browser),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private class SmartRefreshLayout(context: Context) : SwipeRefreshLayout(context) {
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val density = context.resources.displayMetrics.density
    private val pullStartPx = maxOf(touchSlop * 2.5f, density * 30f)
    private var startX = 0f
    private var startY = 0f
    private var dragMode = 0
    private var lastBg = Int.MIN_VALUE
    private var lastSurface = Int.MIN_VALUE
    private var lastPrimary = Int.MIN_VALUE
    private var lastStartPx = Int.MIN_VALUE
    private var lastEndPx = Int.MIN_VALUE

    init {
        setDistanceToTriggerSync((density * 116f).roundToInt())
        setSlingshotDistance((density * 150f).roundToInt())
    }

    fun applyAppearance(bg: Int, surface: Int, primary: Int, startPx: Int, endPx: Int) {
        if (bg != lastBg) {
            lastBg = bg
            setBackgroundColor(bg)
            (getChildAt(0) as? WebView)?.setBackgroundColor(bg)
        }
        if (surface != lastSurface) {
            lastSurface = surface
            setProgressBackgroundColorSchemeColor(surface)
        }
        if (primary != lastPrimary) {
            lastPrimary = primary
            setColorSchemeColors(primary)
        }
        if (startPx != lastStartPx || endPx != lastEndPx) {
            lastStartPx = startPx
            lastEndPx = endPx
            setProgressViewOffset(false, startPx, endPx)
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startX = ev.x
                startY = ev.y
                dragMode = 0
                return super.onInterceptTouchEvent(ev)
            }
            MotionEvent.ACTION_MOVE -> {
                if (dragMode == 1) return false
                val dx = abs(ev.x - startX)
                val dy = ev.y - startY
                val ady = abs(dy)
                if (dragMode == 0) {
                    if (dx > touchSlop && dx > ady * 0.65f) {
                        dragMode = 1
                        return false
                    }
                    if (ady > touchSlop && dy < 0f) {
                        dragMode = 1
                        return false
                    }
                    if (dy < pullStartPx || dy <= dx * 1.5f) {
                        return false
                    }
                    dragMode = 2
                }
                return super.onInterceptTouchEvent(ev)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                dragMode = 0
                return super.onInterceptTouchEvent(ev)
            }
        }
        return super.onInterceptTouchEvent(ev)
    }
}
