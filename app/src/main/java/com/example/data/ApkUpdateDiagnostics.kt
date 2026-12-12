package com.example.data

import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

data class ApkInstallDiagnosticReport(
    val apkFilePath: String,
    val fileSizeBytes: Long,
    val isValidApkArchive: Boolean,
    val downloadedPackageName: String?,
    val installedPackageName: String,
    val packageNameMatches: Boolean,
    val installedVersionName: String,
    val installedVersionCode: Long,
    val downloadedVersionName: String?,
    val downloadedVersionCode: Long?,
    val isVersionDowngrade: Boolean,
    val installedCertSha256: String?,
    val downloadedCertSha256: String?,
    val signaturesMatch: Boolean,
    val canRequestPackageInstalls: Boolean,
    val blockerSummary: String?
) {
    val isSafeToInstallInPlace: Boolean
        get() = isValidApkArchive && packageNameMatches && !isVersionDowngrade && signaturesMatch
}

object ApkUpdateDiagnostics {
    fun isZipApkHeader(headerBytes: ByteArray): Boolean {
        return headerBytes.size >= 4 &&
            headerBytes[0] == 0x50.toByte() &&
            headerBytes[1] == 0x4B.toByte() &&
            headerBytes[2] == 0x03.toByte() &&
            headerBytes[3] == 0x04.toByte()
    }

    fun formatShortSha256Fingerprint(certBytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
        return digest.take(6).joinToString(":") { byte -> "%02X".format(byte) }
    }

    fun evaluateCompatibility(
        installedPackageName: String,
        installedVersionCode: Long,
        installedCertFingerprints: Set<String>,
        isValidApkArchive: Boolean,
        downloadedPackageName: String?,
        downloadedVersionCode: Long?,
        downloadedCertFingerprints: Set<String>
    ): CompatibilityOutcome {
        if (!isValidApkArchive) {
            return CompatibilityOutcome(
                packageNameMatches = false,
                isVersionDowngrade = false,
                signaturesMatch = false,
                blockerSummary = "The downloaded file is not a valid Android APK package. If the repository is Private, check your GitHub token in Source."
            )
        }

        if (downloadedPackageName.isNullOrBlank()) {
            return CompatibilityOutcome(
                packageNameMatches = false,
                isVersionDowngrade = false,
                signaturesMatch = false,
                blockerSummary = "Android could not read package metadata from the downloaded APK."
            )
        }

        val packageMatches = downloadedPackageName == installedPackageName
        val downgrade = downloadedVersionCode != null && downloadedVersionCode < installedVersionCode
        val sigMatch = installedCertFingerprints.isNotEmpty() &&
            downloadedCertFingerprints.isNotEmpty() &&
            installedCertFingerprints.any { it in downloadedCertFingerprints }

        val blocker = when {
            !packageMatches ->
                "Package ID mismatch ($downloadedPackageName vs installed $installedPackageName). These are treated as two separate apps."
            !sigMatch && installedCertFingerprints.isNotEmpty() && downloadedCertFingerprints.isNotEmpty() ->
                "Signing certificate mismatch: your installed build (${installedCertFingerprints.first()}) was signed with a different key than this release (${downloadedCertFingerprints.first()}). Save the APK to Downloads, uninstall the old build once, then install this release."
            !sigMatch ->
                "Could not verify matching signing certificates between the installed app and downloaded APK."
            downgrade ->
                "Version downgrade blocked: downloaded build ($downloadedVersionCode) is older than the installed build ($installedVersionCode)."
            else -> null
        }

        return CompatibilityOutcome(
            packageNameMatches = packageMatches,
            isVersionDowngrade = downgrade,
            signaturesMatch = sigMatch,
            blockerSummary = blocker
        )
    }

    data class CompatibilityOutcome(
        val packageNameMatches: Boolean,
        val isVersionDowngrade: Boolean,
        val signaturesMatch: Boolean,
        val blockerSummary: String?
    )

    fun mapPackageInstallerStatus(status: Int, rawMessage: String?): String {
        val cleanRaw = rawMessage?.trim().orEmpty()
        return when (status) {
            PackageInstaller.STATUS_FAILURE_CONFLICT -> when {
                cleanRaw.contains("UPDATE_INCOMPATIBLE", ignoreCase = true) ||
                    cleanRaw.contains("SIGNATURE", ignoreCase = true) ->
                    "Signing certificate mismatch: uninstall the older PocketBeacon build once, then install this APK from Downloads."
                else ->
                    "Package conflict detected ($cleanRaw). Uninstall the older build once and install again."
            }

            PackageInstaller.STATUS_FAILURE_INVALID -> when {
                cleanRaw.contains("DOWNGRADE", ignoreCase = true) ->
                    "Version downgrade blocked: the installed build is newer than this APK."
                else ->
                    "Invalid or corrupted APK package (${cleanRaw.ifBlank { "check download and try again" }})."
            }

            PackageInstaller.STATUS_FAILURE_BLOCKED ->
                "Installation blocked by Android security policy, work profile MDM, or Google Play Protect (${cleanRaw.ifBlank { "check device install policy" }})."

            PackageInstaller.STATUS_FAILURE_ABORTED ->
                "Installation was cancelled before completion."

            PackageInstaller.STATUS_FAILURE_STORAGE ->
                "Not enough free device storage to install the update."

            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE ->
                "This APK is not compatible with this device Android version or CPU."

            else ->
                if (cleanRaw.isNotBlank()) "Install failed: $cleanRaw" else "Android PackageInstaller reported an unknown error (code $status)."
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun buildUnknownSourcesSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    fun buildUninstallCurrentAppIntent(context: Context): Intent {
        return Intent(Intent.ACTION_DELETE, Uri.parse("package:${context.packageName}"))
    }

    fun buildFileProviderUri(context: Context, apkFile: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
    }

    suspend fun inspectDownloadedApk(
        context: Context,
        apkFile: File
    ): ApkInstallDiagnosticReport = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val header = ByteArray(4)
        val validZipHeader = runCatching {
            apkFile.inputStream().use { input ->
                val read = input.read(header)
                read == 4 && isZipApkHeader(header)
            }
        }.getOrDefault(false)

        val installedInfo = getInstalledPackageInfoWithSignatures(pm, context.packageName)
        val installedCode = installedInfo?.let { getVersionCodeCompat(it) } ?: 0L
        val installedVersionName = installedInfo?.versionName ?: "?"
        val installedCerts = installedInfo?.let { extractCertFingerprints(it) }.orEmpty()

        val archiveInfo = if (validZipHeader) {
            getArchivePackageInfoWithSignatures(pm, apkFile.absolutePath)
        } else {
            null
        }
        val downloadedCode = archiveInfo?.let { getVersionCodeCompat(it) }
        val downloadedVersionName = archiveInfo?.versionName
        val downloadedCerts = archiveInfo?.let { extractCertFingerprints(it) }.orEmpty()

        val outcome = evaluateCompatibility(
            installedPackageName = context.packageName,
            installedVersionCode = installedCode,
            installedCertFingerprints = installedCerts,
            isValidApkArchive = validZipHeader && archiveInfo != null,
            downloadedPackageName = archiveInfo?.packageName,
            downloadedVersionCode = downloadedCode,
            downloadedCertFingerprints = downloadedCerts
        )

        ApkInstallDiagnosticReport(
            apkFilePath = apkFile.absolutePath,
            fileSizeBytes = apkFile.length(),
            isValidApkArchive = validZipHeader && archiveInfo != null,
            downloadedPackageName = archiveInfo?.packageName,
            installedPackageName = context.packageName,
            packageNameMatches = outcome.packageNameMatches,
            installedVersionName = installedVersionName,
            installedVersionCode = installedCode,
            downloadedVersionName = downloadedVersionName,
            downloadedVersionCode = downloadedCode,
            isVersionDowngrade = outcome.isVersionDowngrade,
            installedCertSha256 = installedCerts.firstOrNull(),
            downloadedCertSha256 = downloadedCerts.firstOrNull(),
            signaturesMatch = outcome.signaturesMatch,
            canRequestPackageInstalls = canRequestPackageInstalls(context),
            blockerSummary = outcome.blockerSummary
        )
    }

    suspend fun startPackageInstallerSession(
        context: Context,
        apkFile: File
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val installer = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(context.packageName)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    setInstallReason(PackageManager.INSTALL_REASON_USER)
                }
            }
            val sessionId = installer.createSession(params)
            val session = installer.openSession(sessionId)
            try {
                apkFile.inputStream().use { input ->
                    session.openWrite("PocketBeacon.apk", 0L, apkFile.length()).use { output ->
                        input.copyTo(output, bufferSize = 32 * 1024)
                        session.fsync(output)
                    }
                }
                val callbackIntent = Intent(context, UpdateInstallReceiver::class.java)
                val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                } else {
                    PendingIntent.FLAG_UPDATE_CURRENT
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    sessionId,
                    callbackIntent,
                    flags
                )
                session.commit(pendingIntent.intentSender)
            } catch (t: Throwable) {
                session.abandon()
                throw t
            }
            sessionId
        }
    }

    suspend fun saveApkToPublicDownloads(
        context: Context,
        cachedApkFile: File,
        displayFileName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (!cachedApkFile.exists()) {
                error("Downloaded APK file is no longer in cache.")
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, displayFileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
                val itemUri = resolver.insert(collection, values)
                    ?: error("Could not create file in Downloads.")
                resolver.openOutputStream(itemUri)?.use { out ->
                    cachedApkFile.inputStream().use { input ->
                        input.copyTo(out, bufferSize = 32 * 1024)
                    }
                } ?: error("Could not write APK to Downloads.")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(itemUri, values, null, null)
                "Saved $displayFileName to your phone's Downloads folder."
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                downloadsDir.mkdirs()
                val dest = File(downloadsDir, displayFileName)
                cachedApkFile.copyTo(dest, overwrite = true)
                "Saved $displayFileName to Downloads."
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun getInstalledPackageInfoWithSignatures(
        pm: PackageManager,
        packageName: String
    ): PackageInfo? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else {
                pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun getArchivePackageInfoWithSignatures(
        pm: PackageManager,
        archivePath: String
    ): PackageInfo? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageArchiveInfo(
                    archivePath,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else {
                pm.getPackageArchiveInfo(archivePath, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun getVersionCodeCompat(info: PackageInfo): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            info.versionCode.toLong()
        }
    }

    @Suppress("DEPRECATION")
    private fun extractCertFingerprints(info: PackageInfo): Set<String> {
        val rawSignatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo
            when {
                signingInfo == null -> emptyArray()
                signingInfo.hasMultipleSigners() -> signingInfo.apkContentsSigners
                else -> signingInfo.signingCertificateHistory
            }
        } else {
            info.signatures ?: emptyArray()
        }
        return rawSignatures.map { sig ->
            formatShortSha256Fingerprint(sig.toByteArray())
        }.toSet()
    }
}
