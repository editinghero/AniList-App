package com.anilist.wrapper.web

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject

class AniListJsBridge(
    private val onTheme: (String?, String?, String?, Boolean) -> Unit,
    private val onCustomTheme: (String) -> Unit,
    private val onSwap: (Boolean) -> Unit,
    private val onAutoHide: (Boolean) -> Unit,
    private val onRoute: (String) -> Unit,
    private val onUser: (String, String, Int, Boolean, Boolean) -> Unit,
    private val onTopBarScroll: (Boolean) -> Unit,
    private val onPullGate: (Boolean) -> Unit,
    private val onBlob: (String, String, String) -> Unit,
    private val onHaptic: (String) -> Unit,
) {
    @JavascriptInterface
    fun onThemeChanged(bgHex: String?, surfaceHex: String?, primaryHex: String?, isDark: Boolean) =
        onTheme(bgHex, surfaceHex, primaryHex, isDark)

    @JavascriptInterface
    fun onCustomThemeSelected(themeId: String?) = onCustomTheme(themeId ?: CustomThemeId.NONE)

    @JavascriptInterface
    fun onSwapForumNotificationChanged(swapped: Boolean) = onSwap(swapped)

    @JavascriptInterface
    fun onAutoHideNavbarChanged(enabled: Boolean) = onAutoHide(enabled)

    @JavascriptInterface
    fun onRouteChanged(url: String?) {
        if (!url.isNullOrBlank()) onRoute(url)
    }

    @JavascriptInterface
    fun onUserStateChanged(
        username: String?,
        avatarUrl: String?,
        unreadCount: Int,
        isSignedIn: Boolean,
        isLandingPage: Boolean,
    ) = onUser(username.orEmpty(), avatarUrl.orEmpty(), unreadCount.coerceAtLeast(0), isSignedIn, isLandingPage)

    @JavascriptInterface
    fun onTopBarScrollChanged(visible: Boolean) = onTopBarScroll(visible)

    @JavascriptInterface
    fun onPullToRefreshGateChanged(canPull: Boolean) = onPullGate(canPull)

    @JavascriptInterface
    fun onBlobDownload(fileName: String?, mimeType: String?, base64Payload: String?) {
        if (base64Payload.isNullOrBlank()) return
        onBlob(fileName ?: "anilist-export", mimeType ?: "application/octet-stream", base64Payload)
    }

    @JavascriptInterface
    fun haptic(kind: String?) = onHaptic(kind ?: "tick")
}

data class BlurPillRect(
    val leftDp: Float = 0f,
    val topDp: Float = 0f,
    val widthDp: Float = 0f,
    val heightDp: Float = 0f,
    val visible: Boolean = false,
)

class AniListWebEngine(
    private val context: Context,
    private val onThemeChanged: (String?, String?, String?, Boolean) -> Unit,
    private val onCustomThemeSelected: (String) -> Unit,
    private val onSwapForumNotificationChanged: (Boolean) -> Unit,
    private val onAutoHideNavbarChanged: (Boolean) -> Unit,
    private val onRouteChanged: (String) -> Unit,
    private val onUserStateChanged: (String, String, Int, Boolean, Boolean) -> Unit,
    private val onTopBarScrollChanged: (Boolean) -> Unit,
    private val onPullGateChanged: (Boolean) -> Unit,
    private val onBlobDownload: (String, String, String) -> Unit,
    private val onHaptic: (String) -> Unit,
    private val onProgressChanged: (Int) -> Unit,
    private val onPageStarted: (String?) -> Unit,
    private val onPageVisibleOrFinished: (String?) -> Unit,
    private val onMainFrameError: (String?) -> Unit,
    private val onOpenExternalUrl: (String) -> Unit,
    private val onOpenSystemIntent: (String) -> Unit,
    private val onShowFileChooser: (ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams) -> Boolean,
    private val onEnterFullscreen: (View, WebChromeClient.CustomViewCallback) -> Unit,
    private val onExitFullscreen: () -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile private var lastStatusDp = 28
    @Volatile private var lastTopBarDp = 72
    @Volatile private var lastBottomBarDp = 92
    @Volatile private var lastNavDp = 18
    @Volatile private var lastTopBarVisible = true
    @Volatile private var lastBottomBarVisible = true
    @Volatile private var lastHasTopSpace = true
    @Volatile private var lastIsLanding = false
    @Volatile private var lastCustomThemeId = CustomThemeId.NONE
    @Volatile private var lastSwapForumNotification = false
    @Volatile private var lastAutoHideNavbar = false
    @Volatile private var lastTopPillRect = BlurPillRect()
    @Volatile private var lastBottomPillRect = BlurPillRect()

    private var lastInsetsSig = ""
    private var lastTopPillSig = ""
    private var lastBottomPillSig = ""
    private var cssSentForLoad = false
    private var jsSentForLoad = false
    private var documentStartInstalled = false

    private val cssInjectScript: String by lazy {
        val css = runCatching {
            context.assets.open("inject/anilist_inject.css").bufferedReader().use { it.readText() }
        }.getOrDefault("")
        if (css.isBlank()) "" else {
            val q = JSONObject.quote(css)
            "(function(){if(window.top!==window.self)return;function a(){var p=document.head||document.documentElement;if(!p){document.addEventListener('DOMContentLoaded',a,{once:true});return;}var id='anilist-native-css',e=document.getElementById(id);if(!e){e=document.createElement('style');e.id=id;p.appendChild(e);}if(e.textContent!==$q)e.textContent=$q;}window.__alEnsureCss=a;a();})();"
        }
    }

    private val injectedJs: String by lazy {
        runCatching {
            context.assets.open("inject/anilist_inject.js").bufferedReader().use { it.readText() }
        }.getOrDefault("")
    }

    fun updateNetworkCacheMode(webView: WebView?, isOnline: Boolean) {
        val mode = if (isOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
        webView?.settings?.let {
            if (it.cacheMode != mode) it.cacheMode = mode
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun createWebView(initialBgArgb: Int): WebView {
        val webView = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setBackgroundColor(initialBgArgb)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = WebView.OVER_SCROLL_NEVER
        }

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            builtInZoomControls = false
            displayZoomControls = false
            setSupportZoom(false)
            offscreenPreRaster = true
            userAgentString = userAgentString.orEmpty()
                .replace("; wv)", ")")
                .replace("Version/4.0 ", "")
        }

        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        val bridge = AniListJsBridge(
            onTheme = onThemeChanged,
            onCustomTheme = { id ->
                lastCustomThemeId = id
                mainHandler.post { onCustomThemeSelected(id) }
            },
            onSwap = { swapped ->
                lastSwapForumNotification = swapped
                mainHandler.post { onSwapForumNotificationChanged(swapped) }
            },
            onAutoHide = { enabled ->
                lastAutoHideNavbar = enabled
                mainHandler.post { onAutoHideNavbarChanged(enabled) }
            },
            onRoute = { url -> mainHandler.post { onRouteChanged(url) } },
            onUser = { u, a, n, s, l -> mainHandler.post { onUserStateChanged(u, a, n, s, l) } },
            onTopBarScroll = { v -> mainHandler.post { onTopBarScrollChanged(v) } },
            onPullGate = onPullGateChanged,
            onBlob = onBlobDownload,
            onHaptic = { k -> mainHandler.post { onHaptic(k) } },
        )
        webView.addJavascriptInterface(bridge, AniListSiteConfig.JS_BRIDGE_NAME)

        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT) &&
            cssInjectScript.isNotEmpty() && injectedJs.isNotEmpty()
        ) {
            runCatching {
                val origins = setOf("https://anilist.co", "https://*.anilist.co")
                WebViewCompat.addDocumentStartJavaScript(webView, cssInjectScript, origins)
                WebViewCompat.addDocumentStartJavaScript(webView, injectedJs, origins)
                documentStartInstalled = true
            }
        }

        webView.setDownloadListener { url, _, _, _, _ ->
            if (!url.isNullOrBlank() && (url.startsWith("http://") || url.startsWith("https://"))) {
                mainHandler.post { onOpenExternalUrl(url) }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                return handleNavigation(url, request.isForMainFrame)
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                cssSentForLoad = false
                jsSentForLoad = false
                lastInsetsSig = ""
                lastTopPillSig = ""
                lastBottomPillSig = ""
                onPageStarted(url)
            }

            override fun onPageCommitVisible(view: WebView?, url: String?) {
                super.onPageCommitVisible(view, url)
                if (view != null && isAniListPage(url)) {
                    injectAssets(view, forceStateSync = true)
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (view != null && isAniListPage(url)) {
                    if (!documentStartInstalled || !cssSentForLoad || !jsSentForLoad) {
                        injectAssets(view, forceStateSync = false)
                    } else {
                        view.evaluateJavascript(
                            "if(window.__alEnsureCss){window.__alEnsureCss();}if(window.__alRehydrate){window.__alRehydrate();}",
                            null,
                        )
                    }
                    syncNativeState(view, isHomeUrl(url))
                }
                runCatching { CookieManager.getInstance().flush() }
                onPageVisibleOrFinished(url)
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    val code = error?.errorCode ?: 0
                    if (code != ERROR_UNSUPPORTED_SCHEME && code != -3) {
                        onMainFrameError(request.url?.toString())
                    }
                }
            }

            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                mainHandler.post { onMainFrameError(view?.url) }
                return true
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                onProgressChanged(newProgress)
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?,
            ): Boolean {
                if (filePathCallback == null || fileChooserParams == null) return false
                return onShowFileChooser(filePathCallback, fileChooserParams)
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (view == null || callback == null) {
                    super.onShowCustomView(view, callback)
                    return
                }
                onEnterFullscreen(view, callback)
            }

            override fun onHideCustomView() {
                onExitFullscreen()
                super.onHideCustomView()
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?,
            ): Boolean {
                val parent = view ?: return false
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                val temp = WebView(parent.context)
                temp.webViewClient = object : WebViewClient() {
                    private fun routePopup(popup: WebView?, targetUrl: String?) {
                        if (!targetUrl.isNullOrBlank() && targetUrl != "about:blank") {
                            when (val action = LinkPolicy.decide(targetUrl, true)) {
                                LinkAction.Internal -> parent.loadUrl(targetUrl)
                                is LinkAction.ExternalBrowser -> onOpenExternalUrl(action.url)
                                is LinkAction.SystemIntent -> onOpenSystemIntent(action.url)
                                LinkAction.Ignore -> Unit
                            }
                            popup?.let { pv ->
                                mainHandler.post { runCatching { pv.stopLoading(); pv.destroy() } }
                            }
                        }
                    }

                    override fun shouldOverrideUrlLoading(popup: WebView?, req: WebResourceRequest?): Boolean {
                        routePopup(popup, req?.url?.toString())
                        return true
                    }

                    override fun onPageStarted(popup: WebView?, url: String?, favicon: Bitmap?) {
                        routePopup(popup, url)
                    }
                }
                transport.webView = temp
                resultMsg.sendToTarget()
                return true
            }
        }

        return webView
    }

    private fun handleNavigation(url: String, isMainFrame: Boolean): Boolean =
        when (val action = LinkPolicy.decide(url, isMainFrame)) {
            LinkAction.Internal -> false
            is LinkAction.ExternalBrowser -> {
                mainHandler.post { onOpenExternalUrl(action.url) }
                true
            }
            is LinkAction.SystemIntent -> {
                mainHandler.post { onOpenSystemIntent(action.url) }
                true
            }
            LinkAction.Ignore -> true
        }

    private fun isAniListPage(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull() ?: return false
        return LinkPolicy.isAniListHost(host)
    }

    private fun isHomeUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val path = runCatching { Uri.parse(url).path?.lowercase().orEmpty() }.getOrDefault("").trimEnd('/')
        return path.isEmpty() || path == "/home"
    }

    private fun injectAssets(webView: WebView, forceStateSync: Boolean) {
        if (!documentStartInstalled) {
            if (!cssSentForLoad && cssInjectScript.isNotEmpty()) {
                cssSentForLoad = true
                webView.evaluateJavascript(cssInjectScript, null)
            }
            if (!jsSentForLoad && injectedJs.isNotEmpty()) {
                jsSentForLoad = true
                webView.evaluateJavascript(injectedJs, null)
            }
        } else {
            cssSentForLoad = true
            jsSentForLoad = true
        }
        if (forceStateSync) {
            syncNativeState(webView, isHomeUrl(webView.url))
        }
    }

    private fun syncNativeState(webView: WebView, allowTopOverride: Boolean) {
        applyCustomTheme(webView, lastCustomThemeId, force = true)
        applySwapForumNotification(webView, lastSwapForumNotification, force = true)
        applyAutoHideNavbar(webView, lastAutoHideNavbar, force = true)
        applyWebInsets(webView, allowTopOverride, force = true)
        applyPillRect(webView, "top", lastTopPillRect, allowTopOverride, force = true)
        applyPillRect(webView, "bottom", lastBottomPillRect, true, force = true)
    }

    fun applyCustomTheme(webView: WebView?, themeId: String, force: Boolean = false) {
        if (!force && themeId == lastCustomThemeId && webView != null) return
        lastCustomThemeId = themeId
        if (webView != null && isAniListPage(webView.url)) {
            val safe = JSONObject.quote(themeId)
            webView.evaluateJavascript(
                "window.__alActiveCustomTheme=$safe;window.__alApplyCustomTheme&&window.__alApplyCustomTheme($safe);",
                null,
            )
        }
    }

    fun applySwapForumNotification(webView: WebView?, swapped: Boolean, force: Boolean = false) {
        if (!force && swapped == lastSwapForumNotification && webView != null) return
        lastSwapForumNotification = swapped
        if (webView != null && isAniListPage(webView.url)) {
            webView.evaluateJavascript(
                "window.__alSwapForumNotif=$swapped;window.__alApplySwapForumNotification&&window.__alApplySwapForumNotification($swapped);",
                null,
            )
        }
    }

    fun applyAutoHideNavbar(webView: WebView?, enabled: Boolean, force: Boolean = false) {
        if (!force && enabled == lastAutoHideNavbar && webView != null) return
        lastAutoHideNavbar = enabled
        if (webView != null && isAniListPage(webView.url)) {
            webView.evaluateJavascript(
                "window.__alAutoHideNavbar=$enabled;window.__alApplyAutoHideNavbar&&window.__alApplyAutoHideNavbar($enabled);",
                null,
            )
        }
    }

    fun updateWebInsets(
        webView: WebView?,
        statusDp: Int,
        navDp: Int,
        topBarDp: Int,
        bottomBarDp: Int,
        topBarVisible: Boolean,
        bottomBarVisible: Boolean,
        hasTopSpace: Boolean,
        isLanding: Boolean,
    ) {
        lastStatusDp = statusDp
        lastNavDp = navDp
        lastTopBarDp = topBarDp
        lastBottomBarDp = bottomBarDp
        lastTopBarVisible = topBarVisible
        lastBottomBarVisible = bottomBarVisible
        lastHasTopSpace = hasTopSpace
        lastIsLanding = isLanding
        if (webView != null && isAniListPage(webView.url)) {
            applyWebInsets(webView)
        }
    }

    fun updateBlurPillRect(webView: WebView?, which: String, rect: BlurPillRect) {
        if (which == "top") lastTopPillRect = rect else lastBottomPillRect = rect
        if (webView != null && isAniListPage(webView.url)) {
            applyPillRect(webView, which, rect)
        }
    }

    private fun applyWebInsets(webView: WebView, allowTopOverride: Boolean = true, force: Boolean = false) {
        val topVis = lastTopBarVisible && allowTopOverride
        val topSpace = lastHasTopSpace && allowTopOverride
        val sig = "$lastStatusDp|$lastTopBarDp|$lastBottomBarDp|$topVis|$topSpace|$lastIsLanding|$lastBottomBarVisible|$lastNavDp"
        if (!force && sig == lastInsetsSig) return
        lastInsetsSig = sig
        webView.evaluateJavascript(
            "window.__alUpdateInsets&&window.__alUpdateInsets($lastStatusDp,$lastTopBarDp,$lastBottomBarDp,$topVis,$topSpace,$lastIsLanding,$lastBottomBarVisible,$lastNavDp);",
            null,
        )
    }

    private fun applyPillRect(
        webView: WebView,
        which: String,
        rect: BlurPillRect,
        allowTopOverride: Boolean = true,
        force: Boolean = false,
    ) {
        val vis = if (which == "top") rect.visible && allowTopOverride else rect.visible
        val sig = "${rect.leftDp}|${rect.topDp}|${rect.widthDp}|${rect.heightDp}|$vis"
        if (which == "top") {
            if (!force && sig == lastTopPillSig) return
            lastTopPillSig = sig
        } else {
            if (!force && sig == lastBottomPillSig) return
            lastBottomPillSig = sig
        }
        val safeWhich = JSONObject.quote(which)
        webView.evaluateJavascript(
            "window.__alUpdatePillRect&&window.__alUpdatePillRect($safeWhich,${rect.leftDp},${rect.topDp},${rect.widthDp},${rect.heightDp},$vis);",
            null,
        )
    }

    fun navigateToPath(webView: WebView?, path: String) {
        val target = webView ?: return
        val normalized = if (path.startsWith("/")) path else "/$path"
        if (!isAniListPage(target.url)) {
            target.loadUrl("${AniListSiteConfig.BASE_URL}$normalized")
            return
        }
        val safe = JSONObject.quote(normalized)
        target.evaluateJavascript(
            "window.__alNavigate?window.__alNavigate($safe):(location.assign('${AniListSiteConfig.BASE_URL}'+$safe),'FULL')",
            null,
        )
    }

    fun scrollToTop(webView: WebView?) {
        webView?.evaluateJavascript(
            "window.__alScrollTop?window.__alScrollTop():window.scrollTo(0,0);",
            null,
        )
    }

    fun handleSmartBack(webView: WebView?, onExitApp: () -> Unit) {
        if (webView == null) {
            onExitApp()
            return
        }
        val ok = runCatching {
            webView.evaluateJavascript(
                "window.__alHandleBack?window.__alHandleBack():'NO_OVERLAY'",
            ) { raw ->
                if (raw?.trim('"') == "DISMISSED_OVERLAY") return@evaluateJavascript
                val back = runCatching {
                    if (webView.canGoBack()) {
                        onTopBarScrollChanged(true)
                        webView.goBack()
                        true
                    } else false
                }.getOrDefault(false)
                if (!back) onExitApp()
            }
        }.isSuccess
        if (!ok) onExitApp()
    }

    companion object {
        fun openCustomTab(context: Context, url: String, toolbarArgb: Int) {
            val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return
            val ok = runCatching {
                val colors = CustomTabColorSchemeParams.Builder()
                    .setToolbarColor(toolbarArgb)
                    .setNavigationBarColor(toolbarArgb)
                    .build()
                CustomTabsIntent.Builder()
                    .setDefaultColorSchemeParams(colors)
                    .setShowTitle(true)
                    .build()
                    .launchUrl(context, uri)
            }.isSuccess
            if (!ok) openSystemIntent(context, url)
        }

        fun openSystemIntent(context: Context, url: String) {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }
}
