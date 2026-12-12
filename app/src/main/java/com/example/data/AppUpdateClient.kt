package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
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
    data class Error(val message: String, val isOffline: Boolean = false) : AppUpdateCheckStatus
}

class ReleaseCheckException(
    message: String,
    val isNoReleasesYet: Boolean = false,
    val isOffline: Boolean = false
) : IOException(message)

object AppUpdateClient {
    const val DEFAULT_REPO_SLUG = "janionut23/App"
    const val AUTO_CHECK_COOLDOWN_MS = 12L * 60L * 60L * 1000L

    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 12_000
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

    fun latestReleaseApiUrl(repoSlug: String): String {
        val normalized = normalizeRepoSlug(repoSlug)
        return "https://api.github.com/repos/$normalized/releases/latest"
    }

    fun releasesPageUrl(repoSlug: String): String {
        val normalized = normalizeRepoSlug(repoSlug)
        return "https://github.com/$normalized/releases"
    }

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fetchLatestRelease(repoSlug: String): AppReleaseInfo = withContext(Dispatchers.IO) {
        val normalizedSlug = normalizeRepoSlug(repoSlug)
        val endpoint = latestReleaseApiUrl(normalizedSlug)
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", "PocketBeacon-Android")
        }

        try {
            val code = conn.responseCode
            if (code == 404) {
                throw ReleaseCheckException(
                    message = "No GitHub Releases published for $normalizedSlug yet.",
                    isNoReleasesYet = true
                )
            }
            if (code == 403 || code == 429) {
                throw ReleaseCheckException(
                    message = "GitHub API rate limit reached. Try again in a few minutes."
                )
            }
            if (code !in 200..299) {
                throw ReleaseCheckException(
                    message = "Update check returned HTTP $code from GitHub."
                )
            }

            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseLatestReleaseJson(body, normalizedSlug)
        } catch (e: ReleaseCheckException) {
            throw e
        } catch (e: IOException) {
            throw ReleaseCheckException(
                message = "Could not reach GitHub. Check your internet connection.",
                isOffline = true
            )
        } finally {
            conn.disconnect()
        }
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
