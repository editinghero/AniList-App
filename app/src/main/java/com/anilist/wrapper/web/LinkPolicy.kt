package com.anilist.wrapper.web

import android.net.Uri

object AniListSiteConfig {
    const val BASE_URL: String = "https://anilist.co"
    const val HOME_URL: String = "https://anilist.co/home"
    const val PRIMARY_HOST: String = "anilist.co"
    const val JS_BRIDGE_NAME: String = "AniListBridge"
}

sealed interface LinkAction {
    data object Internal : LinkAction
    data class ExternalBrowser(val url: String) : LinkAction
    data class SystemIntent(val url: String) : LinkAction
    data object Ignore : LinkAction
}

object LinkPolicy {
    private val PASS_THROUGH_SCHEMES = setOf("about", "data", "blob", "javascript")

    private val INTERNAL_AUTH_HOSTS = setOf(
        "challenges.cloudflare.com",
        "cloudflare.com",
        "accounts.google.com",
        "twitter.com",
        "x.com",
        "api.twitter.com",
    )

    fun decide(url: String, isMainFrame: Boolean): LinkAction {
        if (!isMainFrame) return LinkAction.Internal
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return LinkAction.Ignore
        val scheme = uri.scheme?.lowercase() ?: return LinkAction.Ignore

        if (scheme in PASS_THROUGH_SCHEMES) return LinkAction.Internal
        if (scheme != "http" && scheme != "https") {
            return LinkAction.SystemIntent(url)
        }

        val host = uri.host?.lowercase() ?: return LinkAction.Ignore
        if (isAniListHost(host) || isAuthChallengeHost(host)) {
            return LinkAction.Internal
        }

        return LinkAction.ExternalBrowser(url)
    }

    fun isAniListHost(host: String): Boolean {
        return host == AniListSiteConfig.PRIMARY_HOST ||
            host.endsWith(".${AniListSiteConfig.PRIMARY_HOST}")
    }

    private fun isAuthChallengeHost(host: String): Boolean {
        return host in INTERNAL_AUTH_HOSTS || host.endsWith(".cloudflare.com")
    }
}
