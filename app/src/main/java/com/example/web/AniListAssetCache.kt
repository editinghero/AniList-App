package com.example.web

import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.GZIPInputStream

class AniListAssetCache(private val context: Context) {

    private data class HeaderRule(
        val prefix: String,
        val headers: Map<String, String>,
        val maxAgeSec: Long,
    )

    @Volatile
    var isOnline: Boolean = true

    private val cacheDir: File by lazy {
        File(context.cacheDir, "anilist_http_cache").apply { mkdirs() }
    }

    private val rules: List<HeaderRule> by lazy { loadHeaderRules() }
    private val cleanupExecutor = Executors.newSingleThreadExecutor()
    private val pruningScheduled = AtomicBoolean(false)

    fun warmUp() {
        cleanupExecutor.execute {
            runCatching {
                cacheDir
                rules
            }
        }
    }

    fun intercept(request: WebResourceRequest?): WebResourceResponse? = runCatching {
        if (request == null) return null
        if (!request.method.equals("GET", ignoreCase = true)) return null
        val uri = request.url ?: return null
        if (uri.scheme != "https") return null

        val host = uri.host?.lowercase().orEmpty()
        val path = uri.path.orEmpty()
        val rule = matchCacheableRule(host, path) ?: return null
        val fullUrl = uri.toString()
        val origin = request.requestHeaders?.entries
            ?.firstOrNull { it.key.equals("Origin", ignoreCase = true) }
            ?.value

        val key = sha256(fullUrl)
        val dataFile = File(cacheDir, "$key.bin")
        val metaFile = File(cacheDir, "$key.meta")
        val now = System.currentTimeMillis()

        if (dataFile.exists() && metaFile.exists()) {
            val cached = readCachedResponse(dataFile, metaFile, rule, origin, now)
            if (cached != null) return cached
        }

        if (!isOnline) return null

        fetchAndCache(fullUrl, dataFile, metaFile, rule, origin, request.requestHeaders)
    }.getOrNull()

    private fun matchCacheableRule(host: String, path: String): HeaderRule? {
        val allowedHost = host == "anilist.co" ||
            host == "www.anilist.co" ||
            host == "s4.anilist.co" ||
            host == "fonts.gstatic.com"
        if (!allowedHost) return null

        if (host == "fonts.gstatic.com") {
            return HeaderRule(
                prefix = "/",
                headers = mapOf("Cache-Control" to "public, max-age=31536000, immutable"),
                maxAgeSec = 31536000L,
            )
        }

        return rules.firstOrNull { path.startsWith(it.prefix) }
    }

    private fun readCachedResponse(
        dataFile: File,
        metaFile: File,
        rule: HeaderRule,
        origin: String?,
        now: Long,
    ): WebResourceResponse? {
        return runCatching {
            val lines = metaFile.readLines()
            if (lines.size < 3) return null
            val mime = lines[0].ifBlank { "application/octet-stream" }
            val encoding = lines[1].ifBlank { null }
            val expiresAt = lines[2].toLongOrNull() ?: 0L
            if (isOnline && expiresAt in 1L until now) return null
            val bytes = dataFile.readBytes()
            if (bytes.isEmpty()) return null
            dataFile.setLastModified(now)
            WebResourceResponse(
                mime,
                encoding,
                200,
                "OK",
                buildHeaders(rule, origin),
                ByteArrayInputStream(bytes),
            )
        }.getOrNull()
    }

    private fun fetchAndCache(
        urlStr: String,
        dataFile: File,
        metaFile: File,
        rule: HeaderRule,
        origin: String?,
        requestHeaders: Map<String, String>?,
    ): WebResourceResponse? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 6000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("Accept-Encoding", "gzip")
                requestHeaders?.forEach { (k, v) ->
                    if (k.equals("Accept", ignoreCase = true) ||
                        k.equals("User-Agent", ignoreCase = true) ||
                        k.equals("Referer", ignoreCase = true)
                    ) {
                        setRequestProperty(k, v)
                    }
                }
            }
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) return null

            val contentLength = conn.contentLengthLong
            if (contentLength > MAX_SINGLE_ENTRY_BYTES) return null

            val rawStream = conn.inputStream
            val isGzip = conn.contentEncoding.equals("gzip", ignoreCase = true)
            val stream = if (isGzip) GZIPInputStream(rawStream) else rawStream
            val bytes = stream.use { it.readBytes() }
            if (bytes.isEmpty() || bytes.size > MAX_SINGLE_ENTRY_BYTES) return null

            val (mime, encoding) = parseContentType(conn.contentType, urlStr)
            val expiresAt = System.currentTimeMillis() + (rule.maxAgeSec * 1000L)

            writeAtomically(dataFile, bytes)
            writeAtomically(metaFile, "$mime\n${encoding.orEmpty()}\n$expiresAt".toByteArray())
            schedulePruneIfNeeded()

            WebResourceResponse(
                mime,
                encoding,
                200,
                "OK",
                buildHeaders(rule, origin),
                ByteArrayInputStream(bytes),
            )
        } catch (_: Throwable) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun buildHeaders(rule: HeaderRule, origin: String?): Map<String, String> {
        val map = LinkedHashMap<String, String>(rule.headers.size + 2)
        map.putAll(rule.headers)
        map["Access-Control-Allow-Origin"] = if (!origin.isNullOrBlank()) origin else "*"
        return map
    }

    private fun writeAtomically(target: File, bytes: ByteArray) {
        runCatching {
            val unique = "${Thread.currentThread().id}_${System.nanoTime()}"
            val tmp = File(target.parentFile, "${target.name}.$unique.tmp")
            tmp.writeBytes(bytes)
            if (!tmp.renameTo(target)) {
                tmp.delete()
            }
        }
    }

    private fun schedulePruneIfNeeded() {
        if (!pruningScheduled.compareAndSet(false, true)) return
        cleanupExecutor.execute {
            try {
                val bins = cacheDir.listFiles { f -> f.isFile && f.name.endsWith(".bin") } ?: return@execute
                var total = bins.sumOf { it.length() }
                if (total <= MAX_CACHE_BYTES) return@execute
                val sorted = bins.sortedBy { it.lastModified() }
                for (bin in sorted) {
                    if (total <= TARGET_CACHE_BYTES) break
                    val len = bin.length()
                    val meta = File(cacheDir, bin.name.removeSuffix(".bin") + ".meta")
                    if (bin.delete()) {
                        total -= len
                        meta.delete()
                    }
                }
            } finally {
                pruningScheduled.set(false)
            }
        }
    }

    private fun loadHeaderRules(): List<HeaderRule> {
        val raw = runCatching {
            context.assets.open("_headers").bufferedReader().use { it.readText() }
        }.getOrDefault("")

        val parsed = mutableListOf<HeaderRule>()
        var currentPrefix: String? = null
        var currentHeaders = linkedMapOf<String, String>()

        fun flush() {
            val prefix = currentPrefix ?: return
            if (currentHeaders.isNotEmpty()) {
                val cc = currentHeaders.entries
                    .firstOrNull { it.key.equals("Cache-Control", ignoreCase = true) }
                    ?.value
                    .orEmpty()
                val maxAge = Regex("max-age=(\\d+)").find(cc)?.groupValues?.getOrNull(1)?.toLongOrNull()
                    ?: 86400L
                parsed.add(HeaderRule(prefix, currentHeaders.toMap(), maxAge))
            }
            currentHeaders = linkedMapOf()
        }

        for (line in raw.lineSequence()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue
            if (!line.startsWith(" ") && !line.startsWith("\t") && trimmed.startsWith("/")) {
                flush()
                currentPrefix = trimmed.removeSuffix("*")
            } else if (currentPrefix != null) {
                val idx = trimmed.indexOf(':')
                if (idx > 0) {
                    val key = trimmed.substring(0, idx).trim()
                    val value = trimmed.substring(idx + 1).trim()
                    if (key.isNotEmpty() && value.isNotEmpty()) {
                        currentHeaders[key] = value
                    }
                }
            }
        }
        flush()
        return parsed
    }

    private fun parseContentType(raw: String?, urlStr: String): Pair<String, String?> {
        if (!raw.isNullOrBlank()) {
            val parts = raw.split(';')
            val mime = parts[0].trim().lowercase()
            val charset = parts.drop(1)
                .map { it.trim() }
                .firstOrNull { it.startsWith("charset=", ignoreCase = true) }
                ?.substringAfter('=')
                ?.trim()
                ?.ifBlank { null }
            if (mime.isNotBlank()) return mime to charset
        }
        val cleanUrl = urlStr.substringBefore('?').lowercase()
        return when {
            cleanUrl.endsWith(".js") -> "application/javascript" to "utf-8"
            cleanUrl.endsWith(".css") -> "text/css" to "utf-8"
            cleanUrl.endsWith(".woff2") -> "font/woff2" to null
            cleanUrl.endsWith(".woff") -> "font/woff" to null
            cleanUrl.endsWith(".svg") -> "image/svg+xml" to "utf-8"
            cleanUrl.endsWith(".png") -> "image/png" to null
            cleanUrl.endsWith(".webp") -> "image/webp" to null
            cleanUrl.endsWith(".jpg") || cleanUrl.endsWith(".jpeg") -> "image/jpeg" to null
            else -> "application/octet-stream" to null
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }

    companion object {
        private const val MAX_SINGLE_ENTRY_BYTES = 6L * 1024L * 1024L
        private const val MAX_CACHE_BYTES = 64L * 1024L * 1024L
        private const val TARGET_CACHE_BYTES = 48L * 1024L * 1024L
    }
}
