package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppReleaseInfo(
    val tagName: String,
    val versionName: String,
    val versionCode: Int?,
    val title: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val releasePageUrl: String,
    val hasDirectApkAsset: Boolean,
    val publishedAt: String? = null
)

sealed interface AppUpdateCheckStatus {
    data object Idle : AppUpdateCheckStatus
    data object Checking : AppUpdateCheckStatus
    data class UpToDate(val checkedAtMs: Long, val latestTag: String? = null) : AppUpdateCheckStatus
    data class UpdateAvailable(val release: AppReleaseInfo, val checkedAtMs: Long) : AppUpdateCheckStatus
    data class Error(
        val message: String,
        val isOffline: Boolean = false,
        val isPrivateOrAuthError: Boolean = false
    ) : AppUpdateCheckStatus
}

class ReleaseCheckException(
    message: String,
    val isNoReleasesYet: Boolean = false,
    val isOffline: Boolean = false,
    val isPrivateOrAuthError: Boolean = false
) : IOException(message)

object AppUpdateClient {
    const val DEFAULT_REPO_SLUG = "janionut23/App"
    const val AUTO_CHECK_COOLDOWN_MS = 12L * 60L * 60L * 1000L

    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 12_000
    private const val MAX_REDIRECTS = 5
    private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$")
    private val BUILD_MARKER_REGEX = Regex("(?:\\[build:|build\\s*[:=]\\s*)(\\d+)\\]?", RegexOption.IGNORE_CASE)

    fun normalizeRepoSlug(rawInput: String): String {
        val trimmed = rawInput.trim().trimEnd('/')
        if (trimmed.isBlank()) return DEFAULT_REPO_SLUG

        val candidate = when {
            trimmed.startsWith("https://github.com/", ignoreCase = true) ||
                trimmed.startsWith("http://github.com/", ignoreCase = true) -> {
                trimmed.substringAfter("github.com/", "")
                    .split("/")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("/")
            }
            trimmed.startsWith("github.com/", ignoreCase = true) -> {
                trimmed.substringAfter("github.com/", "")
                    .split("/")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("/")
            }
            trimmed.startsWith("git@github.com:", ignoreCase = true) -> {
                trimmed.substringAfter("git@github.com:", "")
                    .removeSuffix(".git")
                    .split("/")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("/")
            }
            else -> trimmed.removeSuffix(".git")
        }

        val cleaned = candidate.removeSuffix(".git").trim('/')
        if (!REPO_SLUG_REGEX.matches(cleaned)) {
            throw IllegalArgumentException(
                "Enter a valid GitHub repository as owner/repo (for example: janionut23/App)."
            )
        }
        return cleaned
    }

    fun normalizeAccessToken(rawToken: String?): String? {
        return rawToken?.trim()?.takeIf { it.isNotBlank() }
    }

    fun latestReleaseApiUrl(repoSlug: String): String {
        val normalized = normalizeRepoSlug(repoSlug)
        return "https://api.github.com/repos/$normalized/releases/latest"
    }

    fun latestReleaseWebUrl(repoSlug: String): String {
        val normalized = normalizeRepoSlug(repoSlug)
        return "https://github.com/$normalized/releases/latest"
    }

    fun releasesPageUrl(repoSlug: String): String {
        val normalized = normalizeRepoSlug(repoSlug)
        return "https://github.com/$normalized/releases"
    }

    /**
     * Permissive check used only to avoid unnecessary silent background startup checks when
     * clearly offline. Manual checks always attempt live HTTPS regardless of this helper.
     */
    fun isNetworkAvailable(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val active = cm.activeNetwork
            if (active != null) {
                val activeCaps = cm.getNetworkCapabilities(active)
                if (activeCaps != null && activeCaps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    return true
                }
            }
            @Suppress("DEPRECATION")
            cm.allNetworks.any { network ->
                val caps = cm.getNetworkCapabilities(network)
                caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            }
        } catch (_: SecurityException) {
            true
        }
    }

    private data class HttpResponse(
        val code: Int,
        val locationHeader: String?,
        val body: String
    )

    suspend fun fetchLatestRelease(
        repoSlug: String,
        accessToken: String? = null
    ): AppReleaseInfo = withContext(Dispatchers.IO) {
        val normalizedSlug = normalizeRepoSlug(repoSlug)
        val cleanToken = normalizeAccessToken(accessToken)
        val endpoint = latestReleaseApiUrl(normalizedSlug)

        try {
            val response = executeGetFollowingRedirects(
                initialUrl = endpoint,
                accessToken = cleanToken,
                acceptHeader = "application/vnd.github+json",
                includeGithubApiVersion = true
            )
            val code = response.code

            if (code == 401) {
                throw ReleaseCheckException(
                    message = "GitHub rejected your token for $normalizedSlug (HTTP 401). Update or clear the token in Source.",
                    isPrivateOrAuthError = true
                )
            }

            if (code == 404) {
                if (cleanToken != null) {
                    throw ReleaseCheckException(
                        message = "No published GitHub Releases found for $normalizedSlug yet (or token lacks Contents: Read access).",
                        isNoReleasesYet = true
                    )
                }
                throw ReleaseCheckException(
                    message = "$normalizedSlug is Private or has no published GitHub Releases yet. Make it Public for officer-wide updates, or add a read-only token in Source.",
                    isNoReleasesYet = true,
                    isPrivateOrAuthError = true
                )
            }

            if (code == 403 || code == 429) {
                if (cleanToken == null) {
                    val webFallback = tryFetchPublicWebFallback(normalizedSlug)
                    if (webFallback != null) {
                        return@withContext webFallback
                    }
                    throw ReleaseCheckException(
                        message = "GitHub API rate limit reached on this network (HTTP $code). Try again shortly or add a read-only token in Source."
                    )
                }
                throw ReleaseCheckException(
                    message = "GitHub denied access for this token (HTTP $code). Ensure it has Contents: Read permission on $normalizedSlug.",
                    isPrivateOrAuthError = true
                )
            }

            if (code !in 200..299) {
                throw ReleaseCheckException(
                    message = "Update check returned HTTP $code from GitHub."
                )
            }

            parseLatestReleaseJson(response.body, normalizedSlug)
        } catch (e: ReleaseCheckException) {
            throw e
        } catch (e: UnknownHostException) {
            throw ReleaseCheckException(
                message = "Could not resolve GitHub over this connection. Check Wi-Fi, mobile data, or Private DNS.",
                isOffline = true
            )
        } catch (e: ConnectException) {
            throw ReleaseCheckException(
                message = "Could not connect to GitHub. Check mobile data, Wi-Fi, or VPN settings.",
                isOffline = true
            )
        } catch (e: NoRouteToHostException) {
            throw ReleaseCheckException(
                message = "No network route to GitHub. Check your active phone connection.",
                isOffline = true
            )
        } catch (e: SocketTimeoutException) {
            throw ReleaseCheckException(
                message = "GitHub request timed out. Check signal strength and try again.",
                isOffline = true
            )
        } catch (e: SSLException) {
            throw ReleaseCheckException(
                message = "Secure HTTPS handshake with GitHub failed (${e.localizedMessage ?: "TLS error"})."
            )
        } catch (e: SecurityException) {
            throw ReleaseCheckException(
                message = "Network access is restricted by device or policy settings."
            )
        } catch (e: IOException) {
            throw ReleaseCheckException(
                message = "Network error contacting GitHub (${e.localizedMessage ?: e.javaClass.simpleName}).",
                isOffline = true
            )
        }
    }

    private fun executeGetFollowingRedirects(
        initialUrl: String,
        accessToken: String?,
        acceptHeader: String,
        includeGithubApiVersion: Boolean,
        followRedirects: Boolean = true
    ): HttpResponse {
        var currentUrl = initialUrl
        var sendAuth = accessToken != null && isGithubApiHost(currentUrl)

        repeat(MAX_REDIRECTS + 1) { attempt ->
            val parsedUrl = URL(currentUrl)
            val conn = (parsedUrl.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", acceptHeader)
                if (includeGithubApiVersion && isGithubApiHost(currentUrl)) {
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                }
                setRequestProperty("User-Agent", "PocketBeacon-Android")
                if (sendAuth && accessToken != null) {
                    setRequestProperty("Authorization", "Bearer $accessToken")
                }
            }

            try {
                val code = conn.responseCode
                val location = conn.getHeaderField("Location")
                if (followRedirects && code in setOf(301, 302, 303, 307, 308) && !location.isNullOrBlank()) {
                    if (attempt >= MAX_REDIRECTS) {
                        throw ReleaseCheckException("Too many redirects from GitHub.")
                    }
                    val resolvedUrl = URL(parsedUrl, location).toString()
                    if (!resolvedUrl.startsWith("https://", ignoreCase = true)) {
                        throw ReleaseCheckException("Blocked non-HTTPS redirect from GitHub.")
                    }
                    if (!URL(resolvedUrl).host.equals(parsedUrl.host, ignoreCase = true)) {
                        sendAuth = false
                    }
                    currentUrl = resolvedUrl
                } else {
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                    return HttpResponse(code = code, locationHeader = location, body = body)
                }
            } finally {
                conn.disconnect()
            }
        }

        throw ReleaseCheckException("Too many redirects from GitHub.")
    }

    private fun tryFetchPublicWebFallback(normalizedSlug: String): AppReleaseInfo? {
        return runCatching {
            val response = executeGetFollowingRedirects(
                initialUrl = latestReleaseWebUrl(normalizedSlug),
                accessToken = null,
                acceptHeader = "text/html,application/xhtml+xml",
                includeGithubApiVersion = false,
                followRedirects = false
            )
            if (response.code in setOf(301, 302, 303, 307, 308)) {
                val tag = extractTagFromReleasesRedirectUrl(response.locationHeader.orEmpty())
                    ?: return@runCatching null
                buildFallbackRelease(normalizedSlug, tag)
            } else {
                null
            }
        }.getOrNull()
    }

    fun extractTagFromReleasesRedirectUrl(locationUrl: String): String? {
        val marker = "/releases/tag/"
        val idx = locationUrl.indexOf(marker, ignoreCase = true)
        if (idx < 0) return null
        return locationUrl.substring(idx + marker.length)
            .substringBefore('?')
            .substringBefore('#')
            .trim('/')
            .takeIf { it.isNotBlank() }
    }

    fun buildFallbackRelease(repoSlug: String, tagName: String): AppReleaseInfo {
        val normalizedSlug = normalizeRepoSlug(repoSlug)
        val cleanTag = tagName.trim()
        val versionName = extractVersionName(cleanTag, cleanTag)
        val releasePage = "https://github.com/$normalizedSlug/releases/tag/$cleanTag"
        val apkUrl = "https://github.com/$normalizedSlug/releases/download/$cleanTag/PocketBeacon.apk"
        return AppReleaseInfo(
            tagName = cleanTag,
            versionName = versionName,
            versionCode = null,
            title = "PocketBeacon $cleanTag",
            releaseNotes = "Latest release detected from GitHub Releases ($cleanTag).",
            apkDownloadUrl = apkUrl,
            releasePageUrl = releasePage,
            hasDirectApkAsset = true,
            publishedAt = null
        )
    }

    private fun isGithubApiHost(url: String): Boolean {
        return runCatching { URL(url).host.equals("api.github.com", ignoreCase = true) }
            .getOrDefault(false)
    }

    @Suppress("UNCHECKED_CAST")
    fun parseLatestReleaseJson(rawJson: String, repoSlug: String = DEFAULT_REPO_SLUG): AppReleaseInfo {
        val root = MiniJsonParser(rawJson).parse() as? Map<String, Any?>
            ?: throw ReleaseCheckException("Unexpected response format from GitHub Releases.")

        val tagName = (root["tag_name"] as? String)?.trim().orEmpty()
        if (tagName.isBlank()) {
            throw ReleaseCheckException("Release metadata did not include a version tag.")
        }

        val name = (root["name"] as? String)?.trim().takeIf { !it.isNullOrBlank() } ?: tagName
        val body = (root["body"] as? String)?.trim().orEmpty()
        val htmlUrl = (root["html_url"] as? String)?.trim().takeIf { !it.isNullOrBlank() }
            ?: releasesPageUrl(repoSlug)
        val publishedAt = (root["published_at"] as? String)?.trim()?.takeIf { it.isNotBlank() }

        val assets = (root["assets"] as? List<Any?>).orEmpty().mapNotNull { it as? Map<String, Any?> }
        val apkAssets = assets.mapNotNull { asset ->
            val assetName = (asset["name"] as? String)?.trim().orEmpty()
            val downloadUrl = (asset["browser_download_url"] as? String)?.trim().orEmpty()
            if (assetName.endsWith(".apk", ignoreCase = true) && downloadUrl.startsWith("https://")) {
                assetName to downloadUrl
            } else {
                null
            }
        }
        val preferredApkUrl = apkAssets
            .firstOrNull { (assetName, _) -> assetName.equals("PocketBeacon.apk", ignoreCase = true) }
            ?.second
            ?: apkAssets.firstOrNull()?.second

        val parsedVersionCode = BUILD_MARKER_REGEX.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val cleanedVersionName = extractVersionName(tagName, name)

        return AppReleaseInfo(
            tagName = tagName,
            versionName = cleanedVersionName,
            versionCode = parsedVersionCode,
            title = name,
            releaseNotes = sanitizeReleaseNotes(body),
            apkDownloadUrl = preferredApkUrl ?: htmlUrl,
            releasePageUrl = htmlUrl,
            hasDirectApkAsset = preferredApkUrl != null,
            publishedAt = publishedAt
        )
    }

    fun isRemoteReleaseNewer(
        remote: AppReleaseInfo,
        currentVersionCode: Int,
        currentVersionName: String
    ): Boolean {
        val remoteCode = remote.versionCode
        if (remoteCode != null) {
            if (remoteCode > currentVersionCode) return true
            if (remoteCode < currentVersionCode) return false
        }
        return compareSemanticVersions(remote.versionName, currentVersionName) > 0
    }

    fun compareSemanticVersions(remoteVersion: String, localVersion: String): Int {
        val remoteParts = extractNumericSegments(remoteVersion)
        val localParts = extractNumericSegments(localVersion)
        val maxLen = maxOf(remoteParts.size, localParts.size)
        if (maxLen == 0) return 0
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }

    private fun extractVersionName(tagName: String, releaseTitle: String): String {
        val fromTag = tagName.trim().removePrefix("v").removePrefix("V").trim()
        if (fromTag.any { it.isDigit() }) return fromTag
        val fromTitle = releaseTitle.trim().removePrefix("v").removePrefix("V").trim()
        return fromTitle.ifBlank { tagName }
    }

    private fun extractNumericSegments(version: String): List<Int> {
        val core = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        return Regex("\\d+").findAll(core).mapNotNull { it.value.toIntOrNull() }.toList()
    }

    private fun sanitizeReleaseNotes(rawBody: String): String {
        if (rawBody.isBlank()) return "Includes latest PocketBeacon features and verified UK charity updates."
        return rawBody
            .replace(BUILD_MARKER_REGEX, "")
            .lines()
            .map { it.trimEnd() }
            .dropWhile { it.isBlank() }
            .dropLastWhile { it.isBlank() }
            .joinToString("\n")
            .ifBlank { "Includes latest PocketBeacon features and verified UK charity updates." }
    }
}
