package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppReleaseInfo
import com.example.data.AppUpdateClient
import com.example.ui.theme.NumberFontFamily

@Composable
fun DirectoryUpdateBanner(
    release: AppReleaseInfo,
    onViewDetails: () -> Unit,
    onDownloadApk: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("directory_update_banner"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PocketBeacon v${release.versionName} Available",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "New GitHub Release ready for verified in-app download and update.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("directory_update_dismiss_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_dismiss_update),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("directory_update_notes_button")
                ) {
                    Text("What's New", maxLines = 1)
                }
                Button(
                    onClick = onDownloadApk,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("directory_update_download_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_download_apk), maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun AppReleaseNotesDialog(
    release: AppReleaseInfo,
    currentVersionName: String,
    currentVersionCode: Int,
    onDownloadApk: () -> Unit,
    onOpenReleasePage: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.NewReleases,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "PocketBeacon v${release.versionName}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_release_notes_dialog"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Installed: v$currentVersionName (build $currentVersionCode)",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = NumberFontFamily,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        val buildLabel = release.versionCode?.let { " (build $it)" } ?: ""
                        Text(
                            text = "Latest: ${release.tagName}$buildLabel",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = NumberFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    text = "Release Notes",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = release.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Tap Download APK to verify and install the update inside PocketBeacon. If an older build used a different signing key, PocketBeacon will guide you through backing up contacts and completing a one-time reinstall.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (release.hasDirectApkAsset && release.releasePageUrl.isNotBlank()) {
                    TextButton(
                        onClick = onOpenReleasePage,
                        modifier = Modifier.testTag("release_dialog_open_page_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open GitHub Release Page")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDownloadApk,
                modifier = Modifier.testTag("release_dialog_download_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_download_apk))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("release_dialog_dismiss_button")
            ) {
                Text("Later")
            }
        }
    )
}

@Composable
fun UpdateRepoConfigDialog(
    currentSlug: String,
    hasSavedToken: Boolean,
    onSave: (slug: String, newTokenInput: String?, clearExistingToken: Boolean) -> Unit,
    onResetDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    var inputText by remember(currentSlug) { mutableStateOf(currentSlug) }
    var tokenInput by remember(currentSlug, hasSavedToken) { mutableStateOf("") }
    var showToken by remember { mutableStateOf(false) }
    var clearTokenRequested by remember(hasSavedToken) { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val previewSlug = remember(inputText) {
        runCatching { AppUpdateClient.normalizeRepoSlug(inputText) }.getOrNull()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = stringResource(R.string.update_source_dialog_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .testTag("update_repo_config_dialog"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "PocketBeacon checks GitHub Releases from this repository for newer APK builds.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        errorMessage = null
                    },
                    label = { Text("GitHub repository (owner/repo)") },
                    placeholder = { Text(AppUpdateClient.DEFAULT_REPO_SLUG) },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = {
                        if (errorMessage != null) {
                            Text(errorMessage!!)
                        } else if (previewSlug != null) {
                            Text("Releases: github.com/$previewSlug/releases")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_repo_slug_input")
                )

                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = {
                        tokenInput = it
                        if (it.isNotBlank()) {
                            clearTokenRequested = false
                        }
                    },
                    label = { Text(stringResource(R.string.update_token_label)) },
                    placeholder = {
                        Text(
                            if (hasSavedToken && !clearTokenRequested) {
                                "Saved locally (leave blank to keep)"
                            } else {
                                "Optional fine-grained PAT (Contents: Read)"
                            }
                        )
                    },
                    singleLine = true,
                    visualTransformation = if (showToken) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { showToken = !showToken }) {
                            Icon(
                                imageVector = if (showToken) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = stringResource(R.string.cd_toggle_token_visibility)
                            )
                        }
                    },
                    supportingText = {
                        Text(
                            if (clearTokenRequested) {
                                "Saved token will be removed when you tap Save & Check."
                            } else {
                                "Only needed to check a Private repo. Stored strictly on this device. Officers downloading APKs without logging into GitHub need the releases repo set to Public."
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_repo_token_input")
                )

                if (hasSavedToken && !clearTokenRequested) {
                    OutlinedButton(
                        onClick = {
                            clearTokenRequested = true
                            tokenInput = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("update_repo_clear_token_button")
                    ) {
                        Text(stringResource(R.string.action_clear_token))
                    }
                }

                if (previewSlug != AppUpdateClient.DEFAULT_REPO_SLUG) {
                    FilledTonalButton(
                        onClick = {
                            inputText = AppUpdateClient.DEFAULT_REPO_SLUG
                            errorMessage = null
                            onResetDefault()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("update_repo_reset_button")
                    ) {
                        Text("Reset to ${AppUpdateClient.DEFAULT_REPO_SLUG}")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    runCatching { AppUpdateClient.normalizeRepoSlug(inputText) }
                        .onSuccess { normalized ->
                            onSave(normalized, tokenInput, clearTokenRequested)
                        }
                        .onFailure { err -> errorMessage = err.message ?: "Invalid repository format" }
                },
                modifier = Modifier.testTag("update_repo_save_button")
            ) {
                Text("Save & Check")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("update_repo_cancel_button")
            ) {
                Text("Cancel")
            }
        }
    )
}
