package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.AppReleaseInfo
import com.example.data.AppUpdateCheckStatus
import com.example.data.PatrolThemeMode
import com.example.data.UkCounty
import com.example.ui.BeaconUiState
import com.example.ui.theme.NumberFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun InfoScreen(
    state: BeaconUiState,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateDetails: (AppReleaseInfo) -> Unit,
    onDownloadUpdate: (AppReleaseInfo) -> Unit,
    onOpenUpdateRepoConfig: () -> Unit,
    onSetPatrolThemeMode: (PatrolThemeMode) -> Unit,
    onOpenChecklists: () -> Unit,
    modifier: Modifier = Modifier
) {
    val officialCount = state.allHelplines.count { !it.isUserCreated }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("info_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Identity Hero Card
            item(key = "info_hero") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    shadowElevation = 2.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_beacon),
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xD9101D33),
                                            Color(0xEB101D33)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalPolice,
                                        contentDescription = null,
                                        tint = Color(0xFF7CE8F0),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Built for Frontline Policing",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }

                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Text(
                                text = "Rapid offline UK helpline reference designed to help all Police officers access support information quickly.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFDCE5F5)
                            )

                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "$officialCount UK Charities • ${UkCounty.entries.size} Counties • 100% Offline",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF7CE8F0),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Patrol Display Mode Selector (Daylight / Night Patrol / System)
            item(key = "info_display_mode") {
                PatrolDisplayModeCard(
                    selectedMode = state.patrolThemeMode,
                    onSelectMode = onSetPatrolThemeMode
                )
            }

            // About & Purpose Description Card
            item(key = "info_description") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("info_description_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "About PocketBeacon",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "PocketBeacon is an operational frontline aide-memoire built to help UK Police officers rapidly access verified support services, safeguarding checklists, and victim handoff workflows while on duty—especially in areas with poor or no mobile reception.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "From signposting victims of domestic abuse or stalking and navigating acute mental health crises to safeguarding vulnerable children or elderly adults, PocketBeacon equips frontline officers with verified national and county-level UK organisations and tactical triage tools in seconds.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Creators Card
            item(key = "info_credits") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("info_credits_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.info_creators_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        CreditPersonRow(
                            name = stringResource(R.string.info_creator_jan_name),
                            description = stringResource(R.string.info_creator_jan_desc),
                            modifier = Modifier.testTag("info_creator_jan")
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        CreditPersonRow(
                            name = stringResource(R.string.info_creator_ethan_name),
                            description = stringResource(R.string.info_creator_ethan_desc),
                            modifier = Modifier.testTag("info_creator_ethan")
                        )
                    }
                }
            }

            // Field Highlights & Operational Capabilities Card
            item(key = "info_features") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("info_features_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPolice,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Operational Capabilities",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        FeatureGuideRow(
                            icon = Icons.Rounded.OfflineBolt,
                            title = "Zero-Reception UK Helpline Directory",
                            description = "Over 35 verified UK charities across England, Wales, Scotland, and Northern Ireland with county-level triage, working 100% offline without cell reception."
                        )

                        FeatureGuideRow(
                            icon = Icons.Rounded.LocalPolice,
                            title = "Frontline Officer Contact Protocols",
                            description = "Step-by-step guidance on caller eligibility, what to expect on the phone, IDVA/ISAC specialist referrals, and out-of-hours handover arrangements."
                        )

                        FeatureGuideRow(
                            icon = Icons.Rounded.Shield,
                            title = "On-Scene Safeguarding & DARA Checklists",
                            description = "Session-only prompt cards for Domestic Abuse (DARA), Stalking, Child Protection, Vulnerable Adults, and Hate Crime—ensuring key signs are covered with zero case data stored."
                        )

                        FeatureGuideRow(
                            icon = Icons.Rounded.QrCode2,
                            title = "Victim Handoff Packs & Silent Signposting",
                            description = "Discreet digital signposting with scan-and-go QR codes, safe SMS summaries, clipboard export, the 55 Silent Emergency Call guide, and 14 victim language translation cards."
                        )

                        FeatureGuideRow(
                            icon = Icons.Rounded.Lock,
                            title = "Duty Shift Notes & Signposting Log",
                            description = "Local on-shift tracking to log helplines provided and DARA/PPN references for duty debriefs—designed strictly privacy-first with zero personal victim details."
                        )

                        FeatureGuideRow(
                            icon = Icons.Rounded.DarkMode,
                            title = "Tactical Patrol Display Modes",
                            description = "Tailored for operational duty: Standard Day, High-Contrast Night Patrol, and Tactical Red-Light Night Vision to preserve dark adaptation on nocturnal scenes."
                        )

                        FeatureGuideRow(
                            icon = Icons.Rounded.SystemUpdate,
                            title = "Direct Verified In-App Updates",
                            description = "Check releases directly from GitHub, track download progress, verify SHA-256 integrity checksums, and install updates with built-in diagnostics."
                        )

                        FilledTonalButton(
                            onClick = onOpenChecklists,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("info_open_checklists_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.FactCheck,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open On-Scene Checklists")
                        }
                    }
                }
            }

            // App Updates Card (GitHub Releases) — positioned at the bottom
            item(key = "info_app_updates") {
                AppUpdatesCard(
                    state = state,
                    onCheckForUpdates = onCheckForUpdates,
                    onOpenUpdateDetails = onOpenUpdateDetails,
                    onDownloadUpdate = onDownloadUpdate,
                    onOpenUpdateRepoConfig = onOpenUpdateRepoConfig
                )
            }
        }
    }
}

@Composable
private fun PatrolDisplayModeCard(
    selectedMode: PatrolThemeMode,
    onSelectMode: (PatrolThemeMode) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("info_display_mode_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DarkMode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = stringResource(R.string.info_display_mode_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "Lock Night Patrol dark mode to reduce screen glare in patrol vehicles and during night shifts, even if your device stays in Daylight.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                PatrolThemeMode.entries.forEachIndexed { index, mode ->
                    val icon = when (mode) {
                        PatrolThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                        PatrolThemeMode.LIGHT -> Icons.Rounded.LightMode
                        PatrolThemeMode.DARK -> Icons.Rounded.DarkMode
                    }
                    SegmentedButton(
                        selected = selectedMode == mode,
                        onClick = { onSelectMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = PatrolThemeMode.entries.size
                        ),
                        icon = {
                            SegmentedButtonDefaults.Icon(active = selectedMode == mode) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("theme_mode_chip_${mode.code}")
                    ) {
                        Text(
                            text = mode.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppUpdatesCard(
    state: BeaconUiState,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateDetails: (AppReleaseInfo) -> Unit,
    onDownloadUpdate: (AppReleaseInfo) -> Unit,
    onOpenUpdateRepoConfig: () -> Unit
) {
    val updateStatus = state.appUpdateStatus
    val isChecking = updateStatus is AppUpdateCheckStatus.Checking
    val lastCheckText = if (state.lastUpdateCheckMs > 0L) {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.UK).format(Date(state.lastUpdateCheckMs))
    } else {
        "Not checked yet"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("info_updates_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (updateStatus is AppUpdateCheckStatus.UpdateAvailable) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.info_updates_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                UpdateStatusBadge(status = updateStatus)
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Installed: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = NumberFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Last checked: $lastCheckText • Auto-checks when online",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (updateStatus is AppUpdateCheckStatus.UpdateAvailable) {
                val release = updateStatus.release
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "New release ready: ${release.tagName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = release.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { onOpenUpdateDetails(release) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("info_update_notes_button")
                            ) {
                                Text("Release Notes")
                            }
                            Button(
                                onClick = { onDownloadUpdate(release) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("info_download_apk_button")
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
            } else if (updateStatus is AppUpdateCheckStatus.Error) {
                Text(
                    text = updateStatus.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (updateStatus.isPrivateOrAuthError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.testTag("info_update_error_text")
                )
            }

            HoldableCheckUpdatesButton(
                isChecking = isChecking,
                onCheckForUpdates = onCheckForUpdates,
                onOpenUpdateRepoConfig = onOpenUpdateRepoConfig
            )
        }
    }
}

@Composable
private fun HoldableCheckUpdatesButton(
    isChecking: Boolean,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateRepoConfig: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val currentIsChecking by rememberUpdatedState(isChecking)
    val currentOnCheckForUpdates by rememberUpdatedState(onCheckForUpdates)
    val currentOnOpenUpdateRepoConfig by rememberUpdatedState(onOpenUpdateRepoConfig)

    var holdElapsedMs by remember { mutableLongStateOf(0L) }
    var isHolding by remember { mutableStateOf(false) }

    val showHoldRing = isHolding && holdElapsedMs >= 350L
    val holdProgress = ((holdElapsedMs - 350L).coerceAtLeast(0L) / 4650f).coerceIn(0f, 1f)

    val containerColor = if (!isChecking || showHoldRing) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }
    val contentColor = if (!isChecking || showHoldRing) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }

    Surface(
        shape = ButtonDefaults.shape,
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 40.dp)
            .minimumInteractiveComponentSize()
            .clip(ButtonDefaults.shape)
            .indication(interactionSource, LocalIndication.current)
            .semantics { role = Role.Button }
            .testTag("info_check_updates_button")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val press = PressInteraction.Press(down.position)
                    interactionSource.tryEmit(press)
                    isHolding = true
                    holdElapsedMs = 0L
                    var unlockedSource = false
                    val startMs = System.currentTimeMillis()
                    val holdJob = scope.launch {
                        while (true) {
                            delay(50L)
                            val elapsed = System.currentTimeMillis() - startMs
                            holdElapsedMs = elapsed
                            if (elapsed >= 5000L) {
                                unlockedSource = true
                                isHolding = false
                                holdElapsedMs = 0L
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                interactionSource.tryEmit(PressInteraction.Release(press))
                                currentOnOpenUpdateRepoConfig()
                                break
                            }
                        }
                    }

                    var cancelled = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        val pos = change.position
                        if (change.isConsumed ||
                            pos.x < 0f || pos.y < 0f ||
                            pos.x > size.width || pos.y > size.height ||
                            (pos - down.position).getDistance() > viewConfiguration.touchSlop * 2f
                        ) {
                            cancelled = true
                            break
                        }
                    }
                    holdJob.cancel()
                    val elapsedAtRelease = System.currentTimeMillis() - startMs
                    isHolding = false
                    holdElapsedMs = 0L
                    interactionSource.tryEmit(
                        if (cancelled) PressInteraction.Cancel(press) else PressInteraction.Release(press)
                    )
                    if (!cancelled && !unlockedSource && elapsedAtRelease < 450L && !currentIsChecking) {
                        currentOnCheckForUpdates()
                    }
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ButtonDefaults.ContentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                showHoldRing -> {
                    CircularProgressIndicator(
                        progress = { holdProgress },
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.2.dp,
                        color = contentColor,
                        trackColor = contentColor.copy(alpha = 0.25f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_check_updates),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
                isChecking -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = contentColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Checking…",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_check_updates),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateStatusBadge(status: AppUpdateCheckStatus) {
    val (bg, fg, label, icon) = when (status) {
        AppUpdateCheckStatus.Idle -> QuadTuple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Auto-Check On",
            Icons.Rounded.SystemUpdate
        )
        AppUpdateCheckStatus.Checking -> QuadTuple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            "Checking…",
            Icons.Rounded.Refresh
        )
        is AppUpdateCheckStatus.UpToDate -> QuadTuple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            "Up to Date",
            Icons.Rounded.CheckCircle
        )
        is AppUpdateCheckStatus.UpdateAvailable -> QuadTuple(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.onPrimary,
            "v${status.release.versionName} Ready",
            Icons.Rounded.Download
        )
        is AppUpdateCheckStatus.Error -> when {
            status.isOffline -> QuadTuple(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.onSurfaceVariant,
                "Offline",
                Icons.Rounded.CloudOff
            )
            status.isPrivateOrAuthError -> QuadTuple(
                MaterialTheme.colorScheme.errorContainer,
                MaterialTheme.colorScheme.onErrorContainer,
                "Private / Token",
                Icons.Rounded.Lock
            )
            else -> QuadTuple(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.onSurfaceVariant,
                "Check Error",
                Icons.Rounded.CloudOff
            )
        }
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1
            )
        }
    }
}

private data class QuadTuple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun CreditPersonRow(
    name: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FeatureGuideRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
