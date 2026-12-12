package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ApkInstallDiagnosticReport
import com.example.data.AppReleaseInfo
import com.example.ui.theme.NumberFontFamily
import java.util.Locale

sealed interface ApkInstallUiState {
    data object Idle : ApkInstallUiState
    data class Downloading(
        val release: AppReleaseInfo,
        val bytesDownloaded: Long,
        val totalBytes: Long
    ) : ApkInstallUiState

    data class ReadyToInstall(
        val release: AppReleaseInfo,
        val report: ApkInstallDiagnosticReport,
        val infoNotice: String? = null
    ) : ApkInstallUiState

    data class Installing(
        val release: AppReleaseInfo,
        val report: ApkInstallDiagnosticReport
    ) : ApkInstallUiState

    data class Success(
        val release: AppReleaseInfo
    ) : ApkInstallUiState

    data class Error(
        val release: AppReleaseInfo,
        val message: String,
        val report: ApkInstallDiagnosticReport? = null,
        val infoNotice: String? = null
    ) : ApkInstallUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppUpdateInstallerSheet(
    installerState: ApkInstallUiState,
    onRetryDownload: (AppReleaseInfo) -> Unit,
    onInstallApk: () -> Unit,
    onOpenUnknownSourcesSettings: () -> Unit,
    onSaveApkToDownloads: () -> Unit,
    onShareContactsBackup: () -> Unit,
    onUninstallOldBuild: () -> Unit,
    onOpenInBrowser: (AppReleaseInfo) -> Unit,
    onDismiss: () -> Unit
) {
    if (installerState is ApkInstallUiState.Idle) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val release = when (installerState) {
        is ApkInstallUiState.Downloading -> installerState.release
        is ApkInstallUiState.ReadyToInstall -> installerState.release
        is ApkInstallUiState.Installing -> installerState.release
        is ApkInstallUiState.Success -> installerState.release
        is ApkInstallUiState.Error -> installerState.release
        ApkInstallUiState.Idle -> return
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
                .testTag("in_app_update_installer_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.installer_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Release ${release.tagName} • Verified APK Update",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = NumberFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (installerState) {
                is ApkInstallUiState.Downloading -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Downloading PocketBeacon-${release.tagName}.apk…",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (installerState.totalBytes > 0L) {
                                val fraction = (installerState.bytesDownloaded.toFloat() / installerState.totalBytes.toFloat())
                                    .coerceIn(0f, 1f)
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "${formatMegabytes(installerState.bytesDownloaded)} / ${formatMegabytes(installerState.totalBytes)} (${(fraction * 100).toInt()}%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = NumberFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                Text(
                                    text = "${formatMegabytes(installerState.bytesDownloaded)} downloaded…",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = NumberFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is ApkInstallUiState.ReadyToInstall -> {
                    DiagnosticReportSection(report = installerState.report)
                    installerState.infoNotice?.let { notice ->
                        NoticeBanner(isError = false, message = notice)
                    }
                    InstallerActionSection(
                        report = installerState.report,
                        isInstalling = false,
                        onInstallApk = onInstallApk,
                        onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
                        onSaveApkToDownloads = onSaveApkToDownloads,
                        onShareContactsBackup = onShareContactsBackup,
                        onUninstallOldBuild = onUninstallOldBuild
                    )
                }

                is ApkInstallUiState.Installing -> {
                    DiagnosticReportSection(report = installerState.report)
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = "Sending verified package to Android PackageInstaller…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                is ApkInstallUiState.Success -> {
                    NoticeBanner(
                        isError = false,
                        message = "PocketBeacon ${release.tagName} installed cleanly."
                    )
                }

                is ApkInstallUiState.Error -> {
                    installerState.report?.let { report ->
                        DiagnosticReportSection(report = report)
                    }
                    NoticeBanner(isError = true, message = installerState.message)
                    installerState.infoNotice?.let { notice ->
                        NoticeBanner(isError = false, message = notice)
                    }
                    val report = installerState.report
                    if (report != null) {
                        InstallerActionSection(
                            report = report,
                            isInstalling = false,
                            onInstallApk = onInstallApk,
                            onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
                            onSaveApkToDownloads = onSaveApkToDownloads,
                            onShareContactsBackup = onShareContactsBackup,
                            onUninstallOldBuild = onUninstallOldBuild
                        )
                    } else {
                        Button(
                            onClick = { onRetryDownload(release) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("installer_retry_download_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Retry APK Download")
                        }
                    }
                }

                ApkInstallUiState.Idle -> Unit
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { onOpenInBrowser(release) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("installer_open_browser_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_open_in_browser))
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("installer_close_button")
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun DiagnosticReportSection(report: ApkInstallDiagnosticReport) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("installer_diagnostic_card"),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (report.isSafeToInstallInPlace) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Pre-Install Diagnostics",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            DiagnosticCheckRow(
                passed = report.isValidApkArchive,
                title = "APK Integrity",
                detail = if (report.isValidApkArchive) {
                    "Valid Android package (${formatMegabytes(report.fileSizeBytes)})"
                } else {
                    "Corrupted file or HTML web page downloaded"
                }
            )

            DiagnosticCheckRow(
                passed = report.packageNameMatches,
                title = "Package Identity",
                detail = if (report.packageNameMatches) {
                    report.installedPackageName
                } else {
                    "APK ID (${report.downloadedPackageName ?: "Unknown"}) ≠ ${report.installedPackageName}"
                }
            )

            DiagnosticCheckRow(
                passed = !report.isVersionDowngrade && report.downloadedVersionCode != null,
                title = "Build Version",
                detail = "Installed v${report.installedVersionName} (${report.installedVersionCode}) → APK v${report.downloadedVersionName ?: "?"} (${report.downloadedVersionCode ?: "?"})"
            )

            DiagnosticCheckRow(
                passed = report.signaturesMatch,
                title = "Signing Certificate",
                detail = if (report.signaturesMatch) {
                    "Matched key (${report.downloadedCertSha256 ?: "Verified"})"
                } else {
                    "Installed: ${report.installedCertSha256 ?: "Unknown"} ≠ APK: ${report.downloadedCertSha256 ?: "Unknown"}"
                }
            )

            report.blockerSummary?.let { blocker ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                        )
                        Text(
                            text = blocker,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticCheckRow(
    passed: Boolean,
    title: String,
    detail: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (passed) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = NumberFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InstallerActionSection(
    report: ApkInstallDiagnosticReport,
    isInstalling: Boolean,
    onInstallApk: () -> Unit,
    onOpenUnknownSourcesSettings: () -> Unit,
    onSaveApkToDownloads: () -> Unit,
    onShareContactsBackup: () -> Unit,
    onUninstallOldBuild: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (report.isSafeToInstallInPlace) {
            if (!report.canRequestPackageInstalls) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Android requires \"Allow from this source\" enabled once for PocketBeacon to install updates directly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Button(
                    onClick = onOpenUnknownSourcesSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("installer_allow_unknown_sources_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_allow_installs))
                }
            } else {
                Button(
                    onClick = onInstallApk,
                    enabled = !isInstalling,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("installer_install_now_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_install_update))
                }
            }
        } else if (report.isValidApkArchive && !report.signaturesMatch) {
            Text(
                text = "One-Time Key Migration Steps:\n1. Save this release APK to Downloads (so it stays after uninstalling).\n2. Back up any Personal Contacts if needed.\n3. Uninstall the old PocketBeacon once, then open the saved APK from Downloads.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onSaveApkToDownloads,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("installer_save_downloads_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_save_to_downloads))
            }

            FilledTonalButton(
                onClick = onShareContactsBackup,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("installer_backup_contacts_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Backup Saved & Personal Contacts")
            }

            OutlinedButton(
                onClick = onUninstallOldBuild,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("installer_uninstall_old_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Uninstall Old Build Once")
            }
        }
    }
}

@Composable
private fun NoticeBanner(isError: Boolean, message: String) {
    Surface(
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (isError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                },
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                }
            )
        }
    }
}

private fun formatMegabytes(bytes: Long): String {
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return String.format(Locale.UK, "%.1f MB", mb)
}
