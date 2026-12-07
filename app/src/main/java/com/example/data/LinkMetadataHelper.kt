package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

data class LinkPreview(
    val url: String,
    val title: String,
    val domain: String
)

object LinkMetadataHelper {
    private val urlRegex = Regex(
        """(?i)\b((?:https?://|www\.)[^\s<>"{}|\\^`\[\]]+)"""
    )

    private val ogTitleRegex = Regex(
        """(?is)<meta[^>]+(?:property|name)\s*=\s*["'](?:og:title|twitter:title)["'][^>]+content\s*=\s*["']([^"']+)["']"""
    )

    private val ogTitleRevRegex = Regex(
        """(?is)<meta[^>]+content\s*=\s*["']([^"']+)["'][^>]+(?:property|name)\s*=\s*["'](?:og:title|twitter:title)["']"""
    )

    private val htmlTitleRegex = Regex(
        """(?is)<title[^>]*>(.*?)</title>"""
    )

    fun extractFirstUrl(text: String): String? {
        val match = urlRegex.find(text) ?: return null
        var candidate = match.groupValues[1]
            .trimEnd('.', ',', ')', ']', ';', ':', '!', '?')
        if (candidate.startsWith("www.", ignoreCase = true)) {
            candidate = "https://$candidate"
        }
        return candidate.takeIf { it.length >= 10 && extractDomain(it).contains('.') }
    }

    fun extractDomain(rawUrl: String): String {
        val normalized = if (rawUrl.startsWith("http://", true) || rawUrl.startsWith("https://", true)) {
            rawUrl
        } else {
            "https://$rawUrl"
        }
        return runCatching {
            val host = URI(normalized).host.orEmpty()
            host.removePrefix("www.").lowercase()
        }.getOrDefault("")
    }

    suspend fun fetchLinkPreview(rawUrl: String): LinkPreview = withContext(Dispatchers.IO) {
        val normalized = if (rawUrl.startsWith("http://", true) || rawUrl.startsWith("https://", true)) {
            rawUrl
        } else {
            "https://$rawUrl"
        }
        val domain = extractDomain(normalized).ifBlank { normalized }
        val resolvedTitle = runCatching {
            val conn = (URL(normalized).openConnection() as HttpURLConnection).apply {
                connectTimeout = 3500
                readTimeout = 3500
                instanceFollowRedirects = true
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 LumaNote/1.0"
                )
            }
            try {
                val code = conn.responseCode
                if (code in 200..399) {
                    val contentType = conn.contentType.orEmpty().lowercase()
                    if (contentType.isEmpty() || contentType.contains("html")) {
                        val reader = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8))
                        val sb = StringBuilder()
                        val buf = CharArray(2048)
                        var total = 0
                        while (total < 32768) {
                            val read = reader.read(buf)
                            if (read <= 0) break
                            sb.append(buf, 0, read)
                            total += read
                        }
                        reader.close()
                        val html = sb.toString()
                        val rawTitle = ogTitleRegex.find(html)?.groupValues?.getOrNull(1)
                            ?: ogTitleRevRegex.find(html)?.groupValues?.getOrNull(1)
                            ?: htmlTitleRegex.find(html)?.groupValues?.getOrNull(1)
                        decodeBasicHtmlEntities(rawTitle.orEmpty()).trim().take(120)
                    } else {
                        ""
                    }
                } else {
                    ""
                }
            } finally {
                conn.disconnect()
            }
        }.getOrDefault("")

        LinkPreview(
            url = normalized,
            title = resolvedTitle.ifBlank { domain },
            domain = domain
        )
    }

    fun openUrlExternal(context: Context, url: String) {
        val normalized = if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
            url
        } else {
            "https://$url"
        }
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openUrlWithChooser(context: Context, url: String, chooserTitle: String) {
        val normalized = if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
            url
        } else {
            "https://$url"
        }
        runCatching {
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
            val chooser = Intent.createChooser(viewIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    private fun decodeBasicHtmlEntities(input: String): String {
        return input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")
    }
}
